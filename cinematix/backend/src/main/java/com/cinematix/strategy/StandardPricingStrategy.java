package com.cinematix.strategy;

import com.cinematix.entity.Seat;
import com.cinematix.entity.Show;
import org.springframework.stereotype.Component;
import java.time.DayOfWeek;

/**
 * Standard Pricing Strategy with weekend/prime-time surge.
 */
@Component
public class StandardPricingStrategy implements PricingStrategy {

    private static final double BASE_NORMAL    = 180.0;
    private static final double BASE_EXECUTIVE = 250.0;
    private static final double BASE_PREMIUM   = 350.0;
    private static final double BASE_RECLINER  = 500.0;

    @Override
    public double calculatePrice(Seat seat, Show show) {
        double basePrice = switch (seat.getCategory()) {
            case NORMAL    -> BASE_NORMAL;
            case EXECUTIVE -> BASE_EXECUTIVE;
            case PREMIUM   -> BASE_PREMIUM;
            case RECLINER  -> BASE_RECLINER;
        };

        // Weekend surge: +20%
        DayOfWeek day = show.getShowDate().getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            basePrice *= 1.20;
        }

        // Prime time surge: shows between 6PM-10PM get +10%
        int hour = show.getStartTime().getHour();
        if (hour >= 18 && hour <= 22) {
            basePrice *= 1.10;
        }

        // IMAX / 3D / Dolby surcharge
        if (show.getFormat() == Show.ShowFormat.IMAX) {
            basePrice += 100;
        } else if (show.getFormat() == Show.ShowFormat.THREE_D) {
            basePrice += 50;
        } else if (show.getFormat() == Show.ShowFormat.DOLBY_ATMOS) {
            basePrice += 75;
        }

        return Math.round(basePrice * 100.0) / 100.0; // Round to 2 decimals
    }

    @Override
    public String getStrategyName() {
        return "STANDARD";
    }
}
