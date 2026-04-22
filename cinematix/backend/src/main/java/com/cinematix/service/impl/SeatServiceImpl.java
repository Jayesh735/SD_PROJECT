package com.cinematix.service.impl;

import com.cinematix.dto.SeatLockRequestDto;
import com.cinematix.dto.SeatLockResponseDto;
import com.cinematix.dto.ShowSeatDto;
import com.cinematix.entity.*;
import com.cinematix.exception.SeatNotAvailableException;
import com.cinematix.repository.*;
import com.cinematix.service.SeatService;
import com.cinematix.strategy.PricingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SeatServiceImpl - 4-Layer Concurrency Protection:
 * Layer 1: Pessimistic Write Lock (SELECT FOR UPDATE)
 * Layer 2: Optimistic Locking (@Version field)
 * Layer 3: Application status re-check after lock acquired
 * Layer 4: Time-based expiry + scheduler cleanup
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;
    private final PricingStrategy pricingStrategy;

    @Value("${app.seat.lock.duration.minutes:10}")
    private int lockDurationMinutes;

    @Override
    @Transactional(readOnly = true)
    public List<ShowSeatDto> getShowSeats(Long showId, String sessionId) {
        return showSeatRepository.findByShowId(showId)
                .stream().map(ss -> mapToDto(ss, sessionId))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SeatLockResponseDto lockSeats(SeatLockRequestDto request) {
        log.info("Locking {} seats for session {} on show {}", 
            request.getShowSeatIds().size(), request.getSessionId(), request.getShowId());

        releaseSeats(request.getSessionId());

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new RuntimeException("Show not found: " + request.getShowId()));

        try {
            List<ShowSeat> showSeats = showSeatRepository
                    .findAllByIdForUpdate(request.getShowSeatIds());

            if (showSeats.size() != request.getShowSeatIds().size()) {
                throw new SeatNotAvailableException("One or more seats not found");
            }

            List<String> unavailable = new ArrayList<>();
            for (ShowSeat seat : showSeats) {
                if (seat.getStatus() == ShowSeat.SeatStatus.BOOKED ||
                   (seat.getStatus() == ShowSeat.SeatStatus.LOCKED && !seat.isLockExpired())) {
                    unavailable.add(seat.getSeat().getSeatCode());
                }
            }
            if (!unavailable.isEmpty()) {
                throw new SeatNotAvailableException("Seats already taken: " + String.join(", ", unavailable));
            }

            LocalDateTime lockExpiry = LocalDateTime.now().plusMinutes(lockDurationMinutes);
            double totalAmount = 0.0;

            for (ShowSeat ss : showSeats) {
                ss.setStatus(ShowSeat.SeatStatus.LOCKED);
                ss.setLockedBySessionId(request.getSessionId());
                ss.setLockExpiresAt(lockExpiry);
                double price = pricingStrategy.calculatePrice(ss.getSeat(), show);
                ss.setPrice(price);
                totalAmount += price;
            }

            showSeatRepository.saveAll(showSeats);

            double convenienceFee = Math.round(totalAmount * 0.03 * 100.0) / 100.0;
            double finalAmount = totalAmount + convenienceFee;

            log.info("Locked {} seats, expires {}", showSeats.size(), lockExpiry);

            return SeatLockResponseDto.builder()
                    .success(true)
                    .message("Seats locked! Complete payment in " + lockDurationMinutes + " minutes.")
                    .lockedSeatIds(request.getShowSeatIds())
                    .lockExpiresAt(lockExpiry)
                    .totalAmount(totalAmount)
                    .convenienceFee(convenienceFee)
                    .finalAmount(finalAmount)
                    .sessionId(request.getSessionId())
                    .build();

        } catch (ObjectOptimisticLockingFailureException ex) {
            log.warn("Optimistic lock conflict for session {}", request.getSessionId());
            throw new SeatNotAvailableException("Seats were just taken. Please re-select.");
        }
    }

    @Override
    @Transactional
    public void releaseSeats(String sessionId) {
        List<ShowSeat> locked = showSeatRepository.findByLockedBySessionId(sessionId);
        locked.forEach(s -> {
            if (s.getStatus() == ShowSeat.SeatStatus.LOCKED) {
                s.setStatus(ShowSeat.SeatStatus.AVAILABLE);
                s.setLockedBySessionId(null);
                s.setLockExpiresAt(null);
            }
        });
        if (!locked.isEmpty()) showSeatRepository.saveAll(locked);
    }

    @Override
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredLocks() {
        int released = showSeatRepository.releaseExpiredLocks(LocalDateTime.now());
        if (released > 0) log.info("[SCHEDULER] Released {} expired seat locks", released);
    }

    private ShowSeatDto mapToDto(ShowSeat ss, String sessionId) {
        ShowSeat.SeatStatus displayStatus = (ss.getStatus() == ShowSeat.SeatStatus.LOCKED && ss.isLockExpired())
                ? ShowSeat.SeatStatus.AVAILABLE : ss.getStatus();
        return ShowSeatDto.builder()
                .id(ss.getId()).seatId(ss.getSeat().getId())
                .seatCode(ss.getSeat().getSeatCode())
                .rowLabel(ss.getSeat().getRowLabel())
                .seatNumber(ss.getSeat().getSeatNumber())
                .category(ss.getSeat().getCategory().name())
                .status(displayStatus).price(ss.getPrice())
                .lockedByMe(ss.isLockedBySession(sessionId))
                .lockExpiresAt(ss.getLockExpiresAt())
                .build();
    }
}
