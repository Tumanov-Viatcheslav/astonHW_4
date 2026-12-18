package org.astonhw.controllers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Notification Controller", description = "API for sending email notifications, replicates the behavior of Kafka events")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @Operation(summary = "Send email notification to user", description = "Replicates the behavior of Kafka events")
    @ApiResponse(responseCode = "200", description = "Email sent", content = @Content)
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
