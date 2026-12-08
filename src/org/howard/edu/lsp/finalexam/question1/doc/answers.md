Question 1 – Answers
Part C – Design Explanation and Justification
A. Pattern Identification

I used the Strategy pattern.

Strategy interface: PaymentStrategy declares one method, String pay(double amount).
Concrete strategies: CreditCardPayment, PayPalPayment, and BankTransferPayment each implement PaymentStrategy. Each one holds the logic for building its own payment message.
Context: PaymentProcessor keeps a reference to the current strategy (currentStrategy). processPayment(double amount) delegates to it by calling currentStrategy.pay(amount).
Choosing the strategy at runtime: setPaymentType(String) looks up the name in a map from type name to strategy and replaces currentStrategy. The client can switch between CREDIT, PAYPAL, and BANK on the same PaymentProcessor object without creating a new one.
B. Design Justification

The original processPayment used an if/else-if chain on paymentType. Every new payment method meant editing that method, which violates the Open/Closed Principle. It also put all of the payment behaviors into one method, so the class had more than one reason to change.

Strategy fits because the problem is a family of interchangeable algorithms (ways to process a payment) that the client must be able to swap at runtime. In my implementation:

The conditional is gone. processPayment is now a single delegation, currentStrategy.pay(amount), with no checks on the payment type.
Each behavior is encapsulated. Each payment message lives in its own class, so changing how PayPal payments work touches only PayPalPayment.
Behavior can change at runtime. currentStrategy is a field that setPaymentType replaces, so one PaymentProcessor instance can process Credit, then PayPal, then Bank payments (see testSwitchingPaymentTypes and testSwitchBackToOriginalPaymentType).
It is open for extension. A new payment method is a new class that implements PaymentStrategy, registered by name with registerPaymentType. The existing strategy classes and processPayment() stay unchanged.
Behavior is preserved. Each strategy builds its message with the same "... payment: $" + amount expression as the original, so formatting is identical, including for 0.0 and -10.0. No amount validation was added. Unsupported names still throw IllegalArgumentException("Unsupported payment type"). Calling processPayment before any type is selected throws IllegalStateException.
The code programs to an interface. PaymentProcessor depends only on the PaymentStrategy abstraction, not on concrete payment classes, which lowers coupling and makes each strategy easy to test on its own.
Part D – Requirements Evolution (Apple Pay and Google Pay)

To add Apple Pay and Google Pay:

Add a class ApplePayPayment that implements PaymentStrategy, with pay(double amount) returning e.g. "Apple Pay payment: $" + amount.
Add a class GooglePayPayment that implements PaymentStrategy, with pay(double amount) returning e.g. "Google Pay payment: $" + amount.
Register the new type names. There are two options:
Add two lines to the PaymentProcessor constructor: registerPaymentType("APPLEPAY", ApplePayPayment::new); and registerPaymentType("GOOGLEPAY", GooglePayPayment::new);
Or, with no change to PaymentProcessor at all, the client calls processor.registerPaymentType("APPLEPAY", ApplePayPayment::new) at startup.

What does not change: the PaymentStrategy interface, CreditCardPayment, PayPalPayment, BankTransferPayment, setPaymentType(), and processPayment(). No conditional logic is added anywhere. Optionally, new JUnit tests could be added for the two new payment types.