package org.astonhw.controllers;

import org.astonhw.common.dto.UserOperation;
import org.astonhw.dto.SendEmailRequest;
import org.astonhw.services.EmailService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@DisplayName("NotificationController API tests")
public class NotificationControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    EmailService emailService;

    @BeforeEach
    void printStartTestMessage(TestInfo testInfo) {
        System.out.println("==========" + testInfo.getDisplayName() + " started==========");
    }

    @AfterEach
    void printEndTestMessage(TestInfo testInfo) {
        System.out.println("===========" + testInfo.getDisplayName() + " ended===========");
    }

    @Test
    @DisplayName("CREATED, sendCreatedUserEmail, 200")
    void sendCreatedUserEmail_returns200() throws Exception {
        SendEmailRequest emailRequest = new SendEmailRequest(UserOperation.CREATED, "valid1@email.com");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailRequest)))
                .andExpect(status().isOk());

        verify(emailService).sendCreatedUserEmail("valid1@email.com");
    }

    @Test
    @DisplayName("DELETED, sendDeletedUserEmail, 200")
    void sendDeletedUserEmail_returns200() throws Exception {
        SendEmailRequest emailRequest = new SendEmailRequest(UserOperation.DELETED, "valid2@email.com");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailRequest)))
                .andExpect(status().isOk());

        verify(emailService).sendDeletedUserEmail("valid2@email.com");
    }

    @Test
    @DisplayName("Invalid email, 400")
    void sendCreatedUserEmail_whenInvalidEmail_returns400() throws Exception {
        SendEmailRequest emailRequest = new SendEmailRequest(UserOperation.CREATED, "not-an-email");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailRequest)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(emailService);
    }
}
