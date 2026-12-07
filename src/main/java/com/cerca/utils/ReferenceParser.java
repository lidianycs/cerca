/**
 * @author Lidiany Cerqueira
 */
package com.cerca.utils;

import pl.edu.icm.cermine.bibref.CRFBibReferenceParser;
import pl.edu.icm.cermine.bibref.model.BibEntry;
import pl.edu.icm.cermine.bibref.model.BibEntryFieldType;
import pl.edu.icm.cermine.exception.AnalysisException;

import java.util.List;

/** Parses citation text entered manually before it is added to the verification table. */
public class ReferenceParser {

    private static CRFBibReferenceParser parser;

    static {
        try {
            parser = CRFBibReferenceParser.getInstance();
        } catch (AnalysisException e) {
            System.err.println("CERMINE Model Error: " + e.getMessage());
        }
    }

    /** Author and title fields extracted from a single manually entered citation. */
    public static class ParsedData {
        /** Comma-separated author names, or {@code null} if parsing found none. */
        public String authors;
        /** Parsed title, or the cleaned citation text if parsing found no title. */
        public String title;
        
        /**
         * Creates the fields used to populate the source side of a reference row.
         *
         * @param authors author text extracted from the citation
         * @param title title text or a fallback derived from the citation
         */
        public ParsedData(String authors, String title) {
            this.authors = authors;
            this.title = title;
        }
    }

    /**
     * Parses one citation with CERMINE. Blank input returns {@code Unknown} for both fields.
     *
     * @param rawReference source citation, which can include a leading reference number
     * @return the parsed author and title fields for the reference row
     */
    public static ParsedData parse(String rawReference) {
        if (rawReference == null || rawReference.trim().isEmpty()) {
            return new ParsedData("Unknown", "Unknown");
        }

        String cleanRef = rawReference.replaceAll("^[\\[\\(]?\\d+[\\]\\)]?[.,:]?\\s*", "").trim();
        String authors = null;
        String title = null;

        if (parser != null) {
            try {
                BibEntry bibEntry = parser.parseBibReference(cleanRef);
                
                // --- FIX: USE getAllFieldValues ---
                List<String> authorList = bibEntry.getAllFieldValues(BibEntryFieldType.AUTHOR);
                
                if (authorList != null && !authorList.isEmpty()) {
                    authors = String.join(", ", authorList);
                }

                title = bibEntry.getFirstFieldValue(BibEntryFieldType.TITLE);
            } catch (Exception e) {
                // Ignore, proceed to fallback
            }
        }        
        
        // Fallback for title
        if (title == null || title.isEmpty()) {
            title = cleanRef;
        }

        return new ParsedData(authors, clean(title));
    }

    
    private static String clean(String input) {
        if (input == null) return "";
        return input.replaceAll("[.,;]+$", "").trim();
    }
}
