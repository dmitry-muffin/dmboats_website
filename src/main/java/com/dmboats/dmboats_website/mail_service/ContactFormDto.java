package com.dmboats.dmboats_website.mail_service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ContactFormDto {

    public static final String CONSENT_VERSION = "v1";

    private String consentVersion;

    @NotBlank(message = "Услуга обязательна")
    @Size(max = 160, message = "Выберите комплектацию")
    private String service;

    @NotBlank(message = "Имя обязательно")
    @Size(max = 120, message = "Имя должно содержать до 120 символов")
    private String name;

    @Size(max = 32, message = "Телефон должен содержать до 32 символов")
    @Pattern(regexp = "^$|^\\+?(?:[ ().-]*[0-9]){9,15}[ ().-]*$", message = "Укажите корректный телефон")
    private String phone;

    @Email(message = "Укажите корректный email")
    @Size(max = 254, message = "Email должен содержать до 254 символов")
    private String email;

    @Size(max = 120, message = "Город должен содержать до 120 символов")
    private String city;
}
