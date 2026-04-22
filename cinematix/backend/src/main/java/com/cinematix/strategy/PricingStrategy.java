package com.cinematix.strategy;

import com.cinematix.entity.Seat;
import com.cinematix.entity.Show;

/**
 * PricingStrategy - Strategy Pattern for seat pricing.
 *
 * SOLID - OCP: New pricing models (weekend surge, festival pricing)
 * can be added without changing existing code.
 *
 * SYSTEM DESIGN: Real platforms use dynamic pricing based on:
 * - Day of week (weekend premium)
 * - Time of show (prime time slots)
 * - Seat category (Recliner > Premium > Executive > Normal)
 * - Demand (how many seats left)
 * - City tier (Metro vs Tier-2)
 */
public interface PricingStrategy {
    double calculatePrice(Seat seat, Show show);
    String getStrategyName();
}
