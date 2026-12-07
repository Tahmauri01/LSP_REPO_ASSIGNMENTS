package org.howard.edu.lsp.finalexam.question1;

/**
 * Strategy interface for processing a payment.
 * Each payment method provides its own implementation of this interface,
 * so the processing behavior of each method is encapsulated independently.
 */
public interface PaymentStrategy {

    /**
     * Processes a payment of the given amount.
     *
     * @param amount the amount to be paid
     * @return a message describing the processed payment
     */
    String pay(double amount);
}
