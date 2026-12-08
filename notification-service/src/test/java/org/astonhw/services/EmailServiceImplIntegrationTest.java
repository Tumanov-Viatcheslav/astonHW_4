package org.astonhw.services;

import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.mail.autoconfigure.MailSenderAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(
        classes = {
                EmailServiceImpl.class,
                MailSenderAutoConfiguration.class
        }
)
@ActiveProfiles("test")
public class EmailServiceImplIntegrationTest {
    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(GreenMailConfiguration.aConfig()
                    .withUser("test@astonhw.org", "password"))
            .withPerMethodLifecycle(true);

    @Mock
    JavaMailSender mailSender;

    @Autowired
    EmailService emailService;

    @Test
    @DisplayName("sendCreatedUserEmail, message in GreenMail")
    void sendCreatedUserEmail_deliversEmail() throws Exception {
        emailService.sendCreatedUserEmail("valid1@email.com");

        assertThat(greenMail.waitForIncomingEmail(5000, 1)).isTrue();

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertThat(messages).hasSize(1);
        assertThat(messages[0].getAllRecipients()[0].toString()).isEqualTo("valid1@email.com");
        assertThat(messages[0].getSubject()).isEqualTo("Аккаунт создан");
        assertThat(messages[0].getContent().toString()).contains("успешно создан");
    }

    @Test
    @DisplayName("sendDeletedUserEmail, message in GreenMail")
    void sendDeletedUserEmail_deliversEmail() throws Exception {
        emailService.sendDeletedUserEmail("valid2@email.com");

        assertThat(greenMail.waitForIncomingEmail(5000, 1)).isTrue();

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertThat(messages).hasSize(1);
        assertThat(messages[0].getAllRecipients()[0].toString()).isEqualTo("valid2@email.com");
        assertThat(messages[0].getSubject()).isEqualTo("Аккаунт удалён");
        assertThat(messages[0].getContent().toString()).contains("был удалён");
    }
}
