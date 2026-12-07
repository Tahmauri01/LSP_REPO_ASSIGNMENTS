package org.howard.edu.lsp.finalexam.question1;

/**
 * Concrete strategy that processes Credit Card payments.
 */
public class CreditCardPayment implements PaymentStrategy {

    /**
     * Processes a Credit Card payment.
     *
     * @param amount the amount to be paid
     * @return the Credit Card payment message
     */
    @Override
    public String pay(double amount) {
        return "Credit Card payment: $" + amount;
    }
}
