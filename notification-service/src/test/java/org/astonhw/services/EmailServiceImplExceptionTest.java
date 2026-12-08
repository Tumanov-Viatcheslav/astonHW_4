package org.astonhw.services;

import org.astonhw.exceptions.EmailSendingException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowable;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class EmailServiceImplExceptionTest {
    @Mock
    JavaMailSender mailSender;
    @InjectMocks
    EmailServiceImpl emailService;

    @Test
    @DisplayName("SMTP down, EmailSendingException")
    void sendCreatedUserEmail_whenSmtpFails_throwsEmailSendingException() {
        MailSendException smtpError = new MailSendException("SMTP server down");
        doThrow(smtpError).when(mailSender).send(any(SimpleMailMessage.class));

        Throwable thrown = catchThrowable(() -> emailService.sendCreatedUserEmail("valid1@email.com"));

        assertThat(thrown)
                .isInstanceOf(EmailSendingException.class)
                .hasMessageContaining("valid1@email.com")
                .hasMessageContaining("Failed to send email");

        assertThat(thrown.getCause())
                .isSameAs(smtpError)
                .hasMessageContaining("SMTP server down");
    }

    @Test
    @DisplayName("SMTP down (DELETED), EmailSendingException")
    void sendDeletedUserEmail_whenSmtpFails_throwsEmailSendingException() {
        doThrow(new MailSendException("Connection refused"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        assertThatThrownBy(() -> emailService.sendDeletedUserEmail("valid2@email.com"))
                .isInstanceOf(EmailSendingException.class)
                .hasMessageContaining("valid2@email.com")
                .hasCauseInstanceOf(MailSendException.class);
    }

    @Test
    @DisplayName("RuntimeException from MailSender, EmailSendingException")
    void anyRuntimeException_throwsEmailSendingException() {
        doThrow(new RuntimeException("Unexpected"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        assertThatThrownBy(() -> emailService.sendCreatedUserEmail("valid1@email.com"))
                .isInstanceOf(EmailSendingException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }
}
