Question 2 – Answers
Part C – Design Explanation and Justification
Design patterns used and how they are demonstrated

1. Factory Method (document creation)

Product: the Document interface declares String generate().
Concrete products: PdfDocument, WordDocument, and TextDocument each return their own original message, e.g. "Generating PDF document".
Creator: the abstract class DocumentGenerator declares the factory method protected abstract Document createDocument(). Its generate() method uses that factory method. It calls createDocument(), then document.generate(), then records the document in the registry.
Concrete creators: PdfDocumentGenerator, WordDocumentGenerator, and TextDocumentGenerator each override createDocument() to return their own concrete document.

DocumentGenerator.generate() works only with the Document abstraction and never names a concrete type. Subclasses decide which object is created, using inheritance and polymorphism.

2. Singleton (shared registry)

DocumentRegistry has a private constructor, so application code cannot write new DocumentRegistry().
It holds one instance in private static final DocumentRegistry INSTANCE, created once when the class loads.
public static DocumentRegistry getInstance() is the only way to get the registry, and it always returns that same object. testSharedRegistryIdentity checks this with assertSame.
The class is final so it cannot be subclassed to get around the single instance. recordDocument() and getDocumentCount() are synchronized so the count stays correct if generators run on different threads.
Justification of design choices
Separating creation from use. In the original, DocumentGenerator.generate(String type) decided which document to make with an if/else-if chain, and also did the generating and counting. With Factory Method, creation lives in createDocument() in each subclass. The shared steps (generate, then record) live once in DocumentGenerator.generate(). That gets rid of the document-type conditional.
Open/Closed Principle. A new document type is added by writing new classes, not by editing the existing creators or generate().
Accurate application-wide count. The original bug was that every DocumentGenerator built its own DocumentRegistry, so generator1 reported 2 and generator2 reported 1. With Singleton, no generator owns a registry. Both generate() and getDocumentCount() go through DocumentRegistry.getInstance(), so every generator reports the same total (3 and 3 in the expected output).
Counting exactly once, and only on success. generate() calls recordDocument() exactly once, after createDocument() and document.generate() return. If either throws, the method exits before the count is changed.
Eager initialization was chosen because the registry is small and always needed. It gives one instance with no lazy-initialization race to worry about.
How the patterns work together

The two patterns cover separate concerns that meet in one place: the template of the DocumentGenerator.generate() method. Factory Method decides what is created; the subclass's createDocument() supplies it. Singleton decides where the result is recorded; DocumentRegistry.getInstance() supplies the one shared registry. Every concrete generator inherits generate() and getDocumentCount(), so each new generator subclass automatically uses the same registry with no extra code. Creation varies by subclass, and counting stays centralized.

Part D – Requirements Evolution (HTML and CSV)

Classes to add (four new classes):

HtmlDocument implements Document, where generate() returns "Generating HTML document".
CsvDocument implements Document, where generate() returns "Generating CSV document".
HtmlDocumentGenerator extends DocumentGenerator, where createDocument() returns new HtmlDocument().
CsvDocumentGenerator extends DocumentGenerator, where createDocument() returns new CsvDocument().

Classes that do not change:

The Document interface and the abstract DocumentGenerator class, including generate() and getDocumentCount().
The existing products PdfDocument, WordDocument, and TextDocument.
The existing creators PdfDocumentGenerator, WordDocumentGenerator, and TextDocumentGenerator.
DocumentRegistry.

Shared registry requirement: this is met with no extra work. The new generators inherit generate() from DocumentGenerator, which records through DocumentRegistry.getInstance(), so HTML and CSV documents are counted in the same application-wide registry. Optionally, JUnit tests for the HTML and CSV messages and the shared count would be added to DocumentGeneratorTest.