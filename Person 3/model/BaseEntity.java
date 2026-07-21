package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for all persisted domain entities.
 * Demonstrates INHERITANCE and ENCAPSULATION - every entity in the system
 * shares an identity and creation timestamp without repeating the fields.
 */
public abstract class BaseEntity {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private int id;
    private LocalDateTime createdAt;

    protected BaseEntity() {
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedAtDisplay() {
        return createdAt == null ? "-" : createdAt.format(DISPLAY_FORMAT);
    }

    /**
     * Every concrete entity must define how it is represented as text.
     * Forces POLYMORPHISM - each subclass provides its own summary.
     */
    @Override
    public abstract String toString();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity)) return false;
        return this.id == ((BaseEntity) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
