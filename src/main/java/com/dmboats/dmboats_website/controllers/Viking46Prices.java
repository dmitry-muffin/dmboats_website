package com.dmboats.dmboats_website.controllers;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

@ControllerAdvice(assignableTypes = {
        MainPageController.class,
        Viking_4_6_Controller.class,
        Viking_4_6_F_Controller.class,
        Viking_4_6_BR_Controller.class
})
public class Viking46Prices {

    private static final Map<String, Integer> PRICES = Map.of(
            "standardToyama", 1_200_000,
            "standardMercury", 1_400_000,
            "extendedToyama", 1_400_000,
            "extendedMercury", 1_600_000
    );

    @ModelAttribute("viking46Prices")
    public Map<String, Integer> prices() {
        return PRICES;
    }
}
