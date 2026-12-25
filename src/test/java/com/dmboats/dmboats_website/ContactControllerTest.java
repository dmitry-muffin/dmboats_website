package com.dmboats.dmboats_website;

import com.dmboats.dmboats_website.mail_service.ContactController;
import com.dmboats.dmboats_website.mail_service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmailService emailService;

    @Test
    void testSendContactForm_Success() throws Exception {
        String jsonRequest = """
                {
                  "service": "Test Service",
                  "name": "John Doe",
                  "phone": "123456789",
                  "consentVersion": "v1",
                  "city": "Test City"
                }
                """;

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("Заявка успешно отправлена!"));
    }

    @Test
    void testSendContactForm_InvalidRequest() throws Exception {
        String invalidRequest = "{}";

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsRequestWithoutContactDetails() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"service":"Viking 4.1","name":"Иван"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Укажите телефон или email."));

        verifyNoInteractions(emailService);
    }

    @Test
    void rejectsRequestWithoutConsent() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"service":"Viking 4.1","name":"Иван","email":"ivan@example.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Подтвердите согласие на обработку персональных данных."));

        verifyNoInteractions(emailService);
    }

    @Test
    void reportsMailFailureForValidEmailOnlyRequest() throws Exception {
        doThrow(new MailSendException("SMTP unavailable")).when(emailService).sendEmail(any());

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"service":"Viking 4.6BR","name":"Иван","email":"ivan@example.com","consentVersion":"v1"}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("Не удалось отправить заявку. Попробуйте позже."));
    }
}
