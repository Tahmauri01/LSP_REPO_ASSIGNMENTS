package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete creator in the Factory Method pattern that creates {@link TextDocument} objects.
 */
public class TextDocumentGenerator extends DocumentGenerator {

    /**
     * Creates a new Text document.
     *
     * @return a new {@link TextDocument}
     */
    @Override
    protected Document createDocument() {
        return new TextDocument();
    }
}
