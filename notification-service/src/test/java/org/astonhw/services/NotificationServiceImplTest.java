package org.astonhw.services;

import org.astonhw.common.dto.UserEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceImplTest {

    @Mock
    EmailService emailService;

    @InjectMocks
    NotificationServiceImpl notificationService;

    @Test
    @DisplayName("CREATED, sendCreatedUserEmail")
    void sendNotification_whenUserCreated_ok() {
        notificationService.sendNotification(UserEvent.created("valid1@email.com"));

        verify(emailService).sendCreatedUserEmail("valid1@email.com");
        verify(emailService, never()).sendDeletedUserEmail(any());
    }

    @Test
    @DisplayName("DELETED, sendDeletedUserEmail")
    void sendNotification_whenUserDeleted_ok() {
        notificationService.sendNotification(UserEvent.deleted("valid2@email.com"));

        verify(emailService).sendDeletedUserEmail("valid2@email.com");
        verify(emailService, never()).sendCreatedUserEmail(any());
    }

    @Test
    @DisplayName("Null operation, nothing")
    void sendNotification_whenNullOperation_doesNotThrow() {
        notificationService.sendNotification(new UserEvent(null, "valid3@email.com"));

        verifyNoInteractions(emailService);
    }
}
