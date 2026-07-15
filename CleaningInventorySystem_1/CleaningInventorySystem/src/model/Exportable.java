package model;

/**
 * Implemented by any entity that can be flattened into a CSV row.
 * Demonstrates ABSTRACTION/POLYMORPHISM - the report exporter deals with
 * this interface only and never needs to know the concrete entity type.
 */
public interface Exportable {
    String[] toCsvRow();
    String[] csvHeaders();
}
