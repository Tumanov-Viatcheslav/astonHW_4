package org.astonhw.services;

import org.astonhw.common.dto.UserEvent;

/**
 * Service interface for sending user event notifications
 */
public interface NotificationService {
    /**
     * Invokes corresponding email sending method for user operations
     *
     * @param userEvent received user event
     */
    void sendNotification(UserEvent userEvent);
}
