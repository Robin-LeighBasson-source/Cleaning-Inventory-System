package model;

/**
 * Enumerates the two staff roles recognised by the system.
 * Using an enum instead of raw strings avoids typos such as
 * "Supervisor " / "supervisor" causing silent permission bugs.
 */
public enum Role {
    STOREKEEPER("Storekeeper"),
    SUPERVISOR("Supervisor");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Role fromLabel(String label) {
        for (Role r : values()) {
            if (r.label.equalsIgnoreCase(label)) return r;
        }
        return STOREKEEPER;
    }

    @Override
    public String toString() {
        return label;
    }
}
