package com.sahil.repayment.service;

import com.sahil.repayment.event.*;
import com.sahil.repayment.model.Installment;
import com.sahil.repayment.repository.InstallmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RepaymentService {

    private final InstallmentRepository installmentRepository;
    private final KafkaTemplate<String, RepaymentProcessedEvent> kafkaTemplate;

    private static final String REPAYMENT_TOPIC = "repayment-processed";

    // ── Kafka: Listen for loan-approved events ─────────────────
    @KafkaListener(topics = "loan-approved", groupId = "repayment-group")
    public void onLoanApproved(LoanApprovedEvent event) {
        log.info("Received loan-approved event: loanId={}", event.getLoanId());
        createInstallmentSchedule(event);
    }

    // ── Create EMI schedule when loan is approved ──────────────
    // Formula: EMI = P * r * (1+r)^n / ((1+r)^n - 1)
    // Where: P = Principal, r = monthly rate, n = tenure months
    private void createInstallmentSchedule(LoanApprovedEvent event) {
        BigDecimal principal = event.getAmount();
        double annualRate = event.getInterestRate();
        int months = event.getTenureMonths();

        double monthlyRate = annualRate / 12 / 100;
        double emi;

        if (monthlyRate == 0) {
            emi = principal.doubleValue() / months;
        } else {
            double pow = Math.pow(1 + monthlyRate, months);
            emi = principal.doubleValue() * monthlyRate * pow / (pow - 1);
        }

        BigDecimal emiAmount = BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
        List<Installment> installments = new ArrayList<>();

        for (int i = 1; i <= months; i++) {
            installments.add(Installment.builder()
                    .loanId(event.getLoanId())
                    .customerId(event.getCustomerId())
                    .installmentNumber(i)
                    .dueDate(LocalDate.now().plusMonths(i))
                    .amount(emiAmount)
                    .build());
        }

        installmentRepository.saveAll(installments);
        log.info("Created {} installments for loanId={}, EMI={}",
                months, event.getLoanId(), emiAmount);
    }

    // ── MANUAL REPAYMENT: Customer pays manually ───────────────
    public Installment manualRepayment(Long installmentId, BigDecimal paidAmount) {
        Installment inst = getInstallmentById(installmentId);

        if (inst.getStatus() == Installment.InstallmentStatus.PAID ||
            inst.getStatus() == Installment.InstallmentStatus.AUTO_DEBITED) {
            throw new RuntimeException("Installment already paid: " + installmentId);
        }

        inst.setPaidAmount(paidAmount);
        inst.setStatus(Installment.InstallmentStatus.PAID);
        inst.setPaymentType(Installment.PaymentType.MANUAL);
        inst.setPaidAt(LocalDateTime.now());
        Installment saved = installmentRepository.save(inst);

        publishRepaymentEvent(saved, "MANUAL");
        log.info("Manual repayment done: installmentId={}", installmentId);
        return saved;
    }

    // ── AUTO-STRIKE: Mark overdue installments as struck off ───
    // Called by @Scheduler daily at midnight
    public void processAutoStrike() {
        List<Installment> overdue = installmentRepository
                .findByStatusAndDueDateBefore(Installment.InstallmentStatus.PENDING, LocalDate.now());

        for (Installment inst : overdue) {
            inst.setStatus(Installment.InstallmentStatus.AUTO_STRUCK);
            inst.setPaymentType(Installment.PaymentType.AUTO_STRIKE);
            inst.setPaidAt(LocalDateTime.now());
            installmentRepository.save(inst);
            publishRepaymentEvent(inst, "AUTO_STRIKE");
            log.warn("AUTO-STRIKE applied: installmentId={}, loanId={}", inst.getId(), inst.getLoanId());
        }

        log.info("Auto-strike processed {} overdue installments", overdue.size());
    }

    // ── AUTO-DEBIT: Automatically deduct on due date ───────────
    // Called by @Scheduler daily at 9 AM
    public void processAutoDebit() {
        List<Installment> dueTodayList = installmentRepository
                .findByStatusAndDueDate(Installment.InstallmentStatus.PENDING, LocalDate.now());

        for (Installment inst : dueTodayList) {
            // In real world: call payment gateway to deduct from customer account
            // Here we simulate successful deduction
            inst.setPaidAmount(inst.getAmount());
            inst.setStatus(Installment.InstallmentStatus.AUTO_DEBITED);
            inst.setPaymentType(Installment.PaymentType.AUTO_DEBIT);
            inst.setPaidAt(LocalDateTime.now());
            installmentRepository.save(inst);
            publishRepaymentEvent(inst, "AUTO_DEBIT");
            log.info("AUTO-DEBIT processed: installmentId={}, amount={}", inst.getId(), inst.getAmount());
        }

        log.info("Auto-debit processed {} installments", dueTodayList.size());
    }

    public List<Installment> getInstallmentsByLoan(Long loanId) {
        return installmentRepository.findByLoanId(loanId);
    }

    public List<Installment> getInstallmentsByCustomer(Long customerId) {
        return installmentRepository.findByCustomerId(customerId);
    }

    public Installment getInstallmentById(Long id) {
        return installmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Installment not found: " + id));
    }

    private void publishRepaymentEvent(Installment inst, String type) {
        RepaymentProcessedEvent event = RepaymentProcessedEvent.builder()
                .installmentId(inst.getId())
                .loanId(inst.getLoanId())
                .customerId(inst.getCustomerId())
                .amount(inst.getAmount())
                .paymentType(type)
                .status(inst.getStatus().name())
                .build();
        kafkaTemplate.send(REPAYMENT_TOPIC, String.valueOf(inst.getLoanId()), event);
    }
}
