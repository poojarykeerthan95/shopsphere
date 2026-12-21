package com.shopsphere.paymentservice.controller;

import com.shopsphere.paymentservice.model.Payment;
import com.shopsphere.paymentservice.repository.PaymentRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository paymentRepository;
    public PaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }
    @GetMapping
    public List<Payment> listPayments() {
        return paymentRepository.findAll();
    }
}
