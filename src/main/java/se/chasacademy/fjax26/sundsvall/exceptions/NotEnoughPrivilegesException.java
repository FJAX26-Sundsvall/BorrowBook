package se.chasacademy.fjax26.sundsvall.exceptions;

/// Thrown when a user's role does not permit an operation, e.g. a `MEMBER` trying to mark a booking as borrowed.
///
/// Extends `IllegalArgumentException` so existing callers and tests that catch the broader type keep working.
public class NotEnoughPrivilegesException extends IllegalArgumentException {
    /// Creates the exception.
    ///
    /// @param message Description of the missing privilege.
    public NotEnoughPrivilegesException(String message) {
        super(message);
    }
}
