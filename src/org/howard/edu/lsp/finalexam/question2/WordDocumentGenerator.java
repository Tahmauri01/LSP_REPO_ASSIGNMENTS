package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete creator in the Factory Method pattern that creates {@link WordDocument} objects.
 */
public class WordDocumentGenerator extends DocumentGenerator {

    /**
     * Creates a new Word document.
     *
     * @return a new {@link WordDocument}
     */
    @Override
    protected Document createDocument() {
        return new WordDocument();
    }
}
