package com.dmboats.dmboats_website.mail_service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmail(ContactFormDto contactForm) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, "UTF-8");
            helper.setFrom("dmboats_mail_service@mail.ru");
            helper.setTo("zgi1960@mail.ru");
            helper.setSubject("Новая заявка: " + contactForm.getService().replaceAll("[\\p{Cntrl}]", " "));

            helper.setText("""
                    Комплектация: %s
                    Имя отправителя: %s
                    Телефон: %s
                    Email: %s
                    Город: %s
                    Согласие на обработку данных: версия %s, принято %s (UTC)
                    """.formatted(
                    contactForm.getService(),
                    contactForm.getName(),
                    displayValue(contactForm.getPhone()),
                    displayValue(contactForm.getEmail()),
                    displayValue(contactForm.getCity()),
                    contactForm.getConsentVersion(),
                    Instant.now()
            ));
            mailSender.send(mimeMessage);
        } catch (MessagingException exception) {
            throw new MailPreparationException("Не удалось подготовить письмо с заявкой", exception);
        }
    }

    private static String displayValue(String value) {
        return StringUtils.hasText(value) ? value : "Не указан";
    }
}
