package org.howard.edu.lsp.finalexam.question1;

/**
 * Concrete strategy that processes Bank Transfer payments.
 */
public class BankTransferPayment implements PaymentStrategy {

    /**
     * Processes a Bank Transfer payment.
     *
     * @param amount the amount to be paid
     * @return the Bank Transfer payment message
     */
    @Override
    public String pay(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}