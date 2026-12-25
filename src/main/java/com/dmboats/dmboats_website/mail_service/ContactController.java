package com.dmboats.dmboats_website.mail_service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.util.StringUtils;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactController {

    private final EmailService emailService;

    @PostMapping
    public ResponseEntity<String> sendContactForm(@Valid @RequestBody ContactFormDto contactForm) {
        if (!StringUtils.hasText(contactForm.getPhone())
                && !StringUtils.hasText(contactForm.getEmail())) {
            return ResponseEntity.badRequest().body("Укажите телефон или email.");
        }

        if (!ContactFormDto.CONSENT_VERSION.equals(contactForm.getConsentVersion())) {
            return ResponseEntity.badRequest().body("Подтвердите согласие на обработку персональных данных.");
        }

        try {
            emailService.sendEmail(contactForm);
            return ResponseEntity.ok("Заявка успешно отправлена!");
        } catch (MailException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Не удалось отправить заявку. Попробуйте позже.");
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> invalidContactForm(MethodArgumentNotValidException exception) {
        FieldError error = exception.getBindingResult().getFieldError();
        String message = error == null ? "Проверьте данные заявки." : error.getDefaultMessage();
        return ResponseEntity.badRequest().body(message);
    }
}
