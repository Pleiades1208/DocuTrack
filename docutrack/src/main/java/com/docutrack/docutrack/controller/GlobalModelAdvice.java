package com.docutrack.docutrack.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.docutrack.docutrack.config.PaymentInfo;
import com.docutrack.docutrack.model.User;
import com.docutrack.docutrack.repository.UserRepository;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserRepository userRepository;
    private final PaymentInfo paymentInfo;

    public GlobalModelAdvice(UserRepository userRepository, PaymentInfo paymentInfo) {
        this.userRepository = userRepository;
        this.paymentInfo = paymentInfo;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByEmail(principal.getName()).orElse(null);
    }

    @ModelAttribute("paymentInfo")
    public PaymentInfo paymentInfo() {
        return paymentInfo;
    }
}