package org.astonhw.services;

import org.astonhw.exceptions.EmailSendingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailServiceImpl(JavaMailSender mailSender,
                            @Value("${app.mail.from:noreply@astonhw.org}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Implemented via {@link JavaMailSender}
     *
     * @param to {@inheritDoc}
     */
    @Override
    public void sendCreatedUserEmail(String to) {
        send(to, "Аккаунт создан", "Здравствуйте! Ваш аккаунт был успешно создан.");
    }

    /**
     * {@inheritDoc}
     * <p>
     * Implemented via {@link JavaMailSender}
     *
     * @param to {@inheritDoc}
     */
    @Override
    public void sendDeletedUserEmail(String to) {
        send(to, "Аккаунт удалён", "Здравствуйте! Ваш аккаунт был удалён.");
    }

    private void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            logger.info("Email sent: to={}, subject='{}'", to, subject);
        } catch (Exception e) {
            logger.error("Failed to send email: to={}, subject='{}'", to, subject, e);
            throw new EmailSendingException(to, e);
        }
    }
}
