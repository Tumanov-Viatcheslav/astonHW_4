package org.astonhw.controllers;
import jakarta.validation.Valid;
import org.astonhw.common.dto.UserOperation;
import org.astonhw.dto.SendEmailRequest;
import org.astonhw.services.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<Void> sendEmail(@Valid @RequestBody SendEmailRequest emailRequest) {
        switch (emailRequest.operation()) {
            case UserOperation.CREATED -> emailService.sendCreatedUserEmail(emailRequest.email());
            case UserOperation.DELETED -> emailService.sendDeletedUserEmail(emailRequest.email());
            default -> throw new IllegalArgumentException("Unknown operation: " + emailRequest.operation());
        }
        return ResponseEntity.ok().build();
    }
}
