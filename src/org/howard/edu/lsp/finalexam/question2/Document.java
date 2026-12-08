package org.howard.edu.lsp.finalexam.question2;

/**
 * Product abstraction in the Factory Method pattern.
 * Every concrete document type (PDF, Word, Text, ...) implements this interface.
 */
public interface Document {

    /**
     * Generates this document. Generation is represented by a message string.
     *
     * @return the generation message for this document
     */
    String generate();
}
