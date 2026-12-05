package org.howard.edu.lsp.project.web;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Minimal JSON writer, so the web layer needs no third-party libraries.
 * Supports maps, lists, strings, numbers, booleans and {@code null}.
 */
public final class Json {
    
    /**
     * Prevents instantiation of this utility class.
     */
    private Json() {
    }
}
