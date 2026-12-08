package org.astonhw.exceptions;

/**
 * Exception thrown when failed to send email
 */
public class EmailSendingException extends RuntimeException {

  /**
   * @param to receiver's email
   * @param cause cause of exception
   */
  public EmailSendingException(String to, Throwable cause) {
    super("Failed to send email to " + to, cause);
  }
}
