package exception;

/** Thrown when a stock issuance would take a material's quantity below zero. */
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) {
        super(message);
    }
}
