package org.astonhw.exceptions;

public class EmailSendingException extends RuntimeException {

  public EmailSendingException(String to, Throwable cause) {
    super("Failed to send email to " + to, cause);
  }
}
