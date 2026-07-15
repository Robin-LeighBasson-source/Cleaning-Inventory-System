package utils;

import java.util.regex.Pattern;

/**
 * Central place for all field-level validation rules used across the UI.
 * Keeping these static and stateless means every panel validates data the
 * same way, instead of each dialog re-implementing its own checks.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+()\\-\\s]{7,20}$");

    private ValidationUtils() { }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidPassword(String password) {
        // At least 6 characters - kept simple for a coursework system,
        // but centralised so the rule can be tightened in one place.
        return password != null && password.length() >= 6;
    }

    public static int parsePositiveInt(String value, String fieldName) throws exception.ValidationException {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) {
                throw new exception.ValidationException(fieldName + " cannot be negative.");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new exception.ValidationException(fieldName + " must be a whole number.");
        }
    }
}
