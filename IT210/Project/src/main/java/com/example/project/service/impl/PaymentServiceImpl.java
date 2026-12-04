package com.example.project.service.impl;

import com.example.project.dto.payment.PaymentRequest;
import com.example.project.entity.Appointment;
import com.example.project.entity.Payment;
import com.example.project.enums.AppointmentStatus;
import com.example.project.enums.PaymentStatus;
import com.example.project.repository.AppointmentRepository;
import com.example.project.repository.PaymentRepository;
import com.example.project.service.PaymentService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;

    // explicit constructor (không dùng Lombok)
    public PaymentServiceImpl(
            AppointmentRepository appointmentRepository,
            PaymentRepository paymentRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public void createPayment(Integer appointmentId, PaymentRequest request) {
        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Payment payment = paymentRepository.findByAppointmentId(appointmentId)
                .orElseGet(Payment::new);

        payment.setAppointment(appointment);
        payment.setAmount(request.getAmount() != null ? request.getAmount() : 0.0);
        payment.setProvider(
                request.getProvider() != null ? request.getProvider() : "SANDBOX"
        );
        payment.setTransactionCode(UUID.randomUUID().toString().substring(0, 12));
        payment.setStatus("PENDING");
        payment.setCreatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        // PENDING_PAYMENT không tồn tại -> dùng SCHEDULED
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setPaymentStatus(PaymentStatus.UNPAID);
        appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public void handleCallback(String status, String transactionCode) {
        Payment payment = paymentRepository.findByTransactionCode(transactionCode)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        Appointment appointment = payment.getAppointment();

        if ("SUCCESS".equalsIgnoreCase(status)) {
            payment.setStatus("SUCCESS");
            payment.setPaidAt(LocalDateTime.now());

            appointment.setPaymentStatus(PaymentStatus.PAID);
            // CONFIRMED không tồn tại -> dùng SCHEDULED (appointment được thanh toán thành công)
            appointment.setStatus(AppointmentStatus.SCHEDULED);
        } else {
            payment.setStatus("FAILED");
        }

        paymentRepository.save(payment);
        appointmentRepository.save(appointment);
    }
}
