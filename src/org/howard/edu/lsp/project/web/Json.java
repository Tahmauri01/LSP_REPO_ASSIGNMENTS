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
    
    /**
     * Converts a value into JSON text.
     *
     * @param value a {@link Map}, {@link List}, {@link String}, {@link Number}, {@link Boolean} or {@code null};
     *              any other object is written using its {@code toString()} as a string
     * @return the JSON text
     */
    public static String write(Object value) {
        StringBuilder out = new StringBuilder();
        append(out, value);
        return out.toString();
    }

    /**
     * Appends the JSON form of a value to a builder.
     *
     * @param out the builder to append to
     * @param value the value to write
     */
    private static void append(StringBuilder out, Object value) {
        if (value == null) {
            out.append("null");
        } else if (value instanceof Number || value instanceof Boolean) {
            out.append(value);
        } else if (value instanceof Map<?, ?> map) {
            out.append('{');
            Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> entry = it.next();
                appendString(out, String.valueOf(entry.getKey()));
                out.append(':');
                append(out, entry.getValue());
                if (it.hasNext()) {
                    out.append(',');
                }
            }
            out.append('}');
        } else if (value instanceof List<?> list) {
            out.append('[');
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    out.append(',');
                }
                append(out, list.get(i));
            }
            out.append(']');
        } else {
            appendString(out, value.toString());
        }
    }

    /**
     * Appends a quoted, escaped JSON string.
     *
     * @param out the builder to append to
     * @param text the text to write
     */
    private static void appendString(StringBuilder out, String text) {
        out.append('"');
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20 || c == '<' || c == '>' || c == '&') {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
    }
}
