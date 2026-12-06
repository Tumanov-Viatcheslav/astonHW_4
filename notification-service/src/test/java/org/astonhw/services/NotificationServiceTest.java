package org.astonhw.services;

import org.astonhw.common.dto.UserEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    EmailService emailService;

    @InjectMocks
    NotificationService notificationService;

    @BeforeEach
    void printStartTestMessage(TestInfo testInfo) {
        System.out.println("==========" + testInfo.getDisplayName() + " started==========");
    }

    @AfterEach
    void printEndTestMessage(TestInfo testInfo) {
        System.out.println("===========" + testInfo.getDisplayName() + " ended===========");
    }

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
