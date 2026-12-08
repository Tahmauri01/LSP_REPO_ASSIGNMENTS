package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Context class in the Strategy pattern. A PaymentProcessor holds a reference
 * to the currently selected {@link PaymentStrategy} and delegates payment
 * processing to it. The selected strategy can be changed at runtime on the
 * same instance.
 */
public class PaymentProcessor {
    
    /** Maps upper-case payment type names to factories for their strategies. */
    private final Map<String, Supplier<PaymentStrategy>> strategies = new HashMap<>();

    /** The currently selected payment strategy; null until a type is selected. */
    private PaymentStrategy currentStrategy;

    /**
     * Creates a PaymentProcessor that supports the CREDIT, PAYPAL, and BANK
     * payment types. No payment type is selected initially.
     */
    public PaymentProcessor() {
        registerPaymentType("CREDIT", CreditCardPayment::new);
        registerPaymentType("PAYPAL", PayPalPayment::new);
        registerPaymentType("BANK", BankTransferPayment::new);
    }

    /**
     * Registers a payment type name with the strategy that processes it.
     * Names are matched case-insensitively.
     *
     * @param paymentType the payment type name, such as "CREDIT"
     * @param factory     creates the strategy for this payment type
     */
    public void registerPaymentType(String paymentType, Supplier<PaymentStrategy> factory) {
        strategies.put(paymentType.toUpperCase(Locale.ROOT), factory);
    }

    /**
     * Selects the payment strategy by name. Supported names are "CREDIT",
     * "PAYPAL", and "BANK" (case-insensitive), plus any registered types.
     *
     * @param paymentType the payment type name
     * @throws IllegalArgumentException if the payment type is not supported
     */
    public void setPaymentType(String paymentType) {
        Supplier<PaymentStrategy> factory = (paymentType == null)
                ? null
                : strategies.get(paymentType.toUpperCase(Locale.ROOT));
        if (factory == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        currentStrategy = factory.get();
    }

    /**
     * Processes a payment using the currently selected payment strategy.
     *
     * @param amount the amount to be paid
     * @return a message describing the processed payment
     * @throws IllegalStateException if no payment type has been selected
     */
    public String processPayment(double amount) {
        if (currentStrategy == null) {
            throw new IllegalStateException("No payment type selected");
        }
        return currentStrategy.pay(amount);
    }

}