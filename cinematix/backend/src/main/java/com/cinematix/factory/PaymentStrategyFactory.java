package com.cinematix.factory;

import com.cinematix.entity.Payment;
import com.cinematix.strategy.PaymentStrategy;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * PaymentStrategyFactory - Factory Pattern (Creational)
 *
 * SOLID - OCP: New payment methods auto-register by implementing PaymentStrategy.
 * SOLID - DIP: Consumers depend on factory abstraction, not concrete strategies.
 *
 * SYSTEM DESIGN: Uses Spring's dependency injection to collect all
 * PaymentStrategy implementations. No if-else chains needed —
 * new strategies are picked up automatically by Spring.
 *
 * This is also the "Registry" pattern variant of Factory.
 */
@Component
public class PaymentStrategyFactory {

    private final Map<String, PaymentStrategy> strategies;

    // Spring injects all PaymentStrategy beans automatically
    public PaymentStrategyFactory(List<PaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        PaymentStrategy::getPaymentMethod,
                        Function.identity()
                ));
    }

    /**
     * Get the appropriate strategy based on payment method.
     * @throws IllegalArgumentException if method is not supported
     */
    public PaymentStrategy getStrategy(Payment.PaymentMethod method) {
        String key = resolveKey(method);
        PaymentStrategy strategy = strategies.get(key);
        if (strategy == null) {
            throw new IllegalArgumentException("No payment strategy found for method: " + method);
        }
        return strategy;
    }

    private String resolveKey(Payment.PaymentMethod method) {
        return switch (method) {
            case UPI, GOOGLE_PAY, PAYTM -> "UPI";
            case CREDIT_CARD, DEBIT_CARD -> "CARD";
            case NET_BANKING -> "NET_BANKING";
            case WALLET -> "WALLET";
        };
    }
}
