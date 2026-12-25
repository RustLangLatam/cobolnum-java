package io.github.rustlanglatam.cobolnum;

/**
 * Root of every error this library throws.
 *
 * <p>This class is not sealed: a sealed class may permit subclasses in other
 * packages only inside a named module, and the sources must also compile
 * without the module descriptor, for example when copied into another
 * project. Each family below it ({@link
 * io.github.rustlanglatam.cobolnum.edit.EditException} and the others) is
 * sealed within its own package, so a {@code switch} over one family is
 * exhaustive.
 *
 * <p>The subclasses mirror the sentinel errors of the Go module: malformed text
 * or bytes ({@link FormatException}), a value that does not fit
 * ({@link SizeException}), an unusable picture ({@link InvalidPictureException})
 * and one family per sub-package.
 */
public abstract class CobolNumException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  /**
   * Creates an exception with a message.
   *
   * @param message the detail message
   */
  protected CobolNumException(String message) {
    super(message);
  }

  /**
   * Creates an exception with a message and a cause.
   *
   * @param message the detail message
   * @param cause the underlying error, or null
   */
  protected CobolNumException(String message, Throwable cause) {
    super(message, cause);
  }

  /**
   * Tells whether this exception or one of its causes is an instance of a type.
   *
   * @param type the exception type to look for
   * @return true when the chain holds an instance of {@code type}
   */
  public final boolean isCausedBy(Class<? extends Throwable> type) {
    for (Throwable t = this; t != null; t = t.getCause()) {
      if (type.isInstance(t)) {
        return true;
      }
    }
    return false;
  }
}
