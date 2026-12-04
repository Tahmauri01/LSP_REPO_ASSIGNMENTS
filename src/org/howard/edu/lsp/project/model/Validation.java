package org.howard.edu.lsp.project.model;

import java.util.regex.Pattern;
import org.howard.edu.lsp.project.exception.InvalidInputException;

/**
 * Small collection of reusable input checks shared by the domain classes.
 *
 * <p>Centralizing validation keeps the rules consistent and keeps each
 * domain class focused on its own behavior.</p>
 */
public class Validation {
    
    /** A deliberately simple email pattern: something@something.tld. */
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

}
