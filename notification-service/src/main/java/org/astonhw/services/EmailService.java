package org.astonhw.services;

/**
 * Service interface for composing and sending emails
 */
public interface EmailService {
    /**
     * Sends email notification of account creation
     *
     * @param to receiver's email
     */
    void sendCreatedUserEmail(String to);

    /**
     * Sends email notification of account deletion
     *
     * @param to receiver's email
     */
    void sendDeletedUserEmail(String to);
}
