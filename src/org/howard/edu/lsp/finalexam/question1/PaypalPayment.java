
package org.howard.edu.lsp.finalexam.question1;
 
/**
 * Concrete strategy that processes PayPal payments.
 */
public class PayPalPayment implements PaymentStrategy {
 
    /**
     * Processes a PayPal payment.
     *
     * @param amount the amount to be paid
     * @return the PayPal payment message
     */
    @Override
    public String pay(double amount) {
        return "PayPal payment: $" + amount;
    }
}
