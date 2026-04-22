package com.cinematix.repository;

import com.cinematix.entity.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * ShowSeat Repository
 *
 * SYSTEM DESIGN - Concurrency Handling:
 * 1. @Lock(PESSIMISTIC_WRITE) on findByIdForUpdate ensures DB-level row lock
 *    when we're about to change seat status. Prevents two concurrent requests
 *    from both reading AVAILABLE and then both writing LOCKED.
 *
 * 2. The @Version field in ShowSeat entity provides Optimistic Locking as
 *    a second layer — if two transactions somehow pass the pessimistic lock,
 *    only one can commit. The other gets OptimisticLockException.
 *
 * 3. releaseExpiredLocks() is called by a scheduled task to free seats
 *    where the 10-minute payment window has lapsed.
 */
@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowId(Long showId);

    List<ShowSeat> findByShowIdAndStatus(Long showId, ShowSeat.SeatStatus status);

    /**
     * Pessimistic Write Lock - used when locking seats.
     * Only one transaction can hold this lock at a time.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.id = :id")
    Optional<ShowSeat> findByIdForUpdate(@Param("id") Long id);

    /**
     * Pessimistic lock on multiple seats at once (alphabetical seat order to avoid deadlock)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.id IN :ids ORDER BY ss.id")
    List<ShowSeat> findAllByIdForUpdate(@Param("ids") List<Long> ids);

    /**
     * Release locks that have expired - called by scheduler every minute
     */
    @Modifying
    @Query("UPDATE ShowSeat ss SET ss.status = 'AVAILABLE', ss.lockedBySessionId = NULL, " +
           "ss.lockExpiresAt = NULL WHERE ss.status = 'LOCKED' AND ss.lockExpiresAt < :now")
    int releaseExpiredLocks(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(ss) FROM ShowSeat ss WHERE ss.show.id = :showId AND ss.status = 'AVAILABLE'")
    Long countAvailableByShowId(@Param("showId") Long showId);

    List<ShowSeat> findByLockedBySessionId(String sessionId);

    @Query("SELECT ss FROM ShowSeat ss WHERE ss.show.id = :showId AND ss.seat.id IN :seatIds")
    List<ShowSeat> findByShowIdAndSeatIds(@Param("showId") Long showId, @Param("seatIds") List<Long> seatIds);
}
