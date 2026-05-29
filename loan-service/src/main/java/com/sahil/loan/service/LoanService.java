package com.sahil.loan.service;

import com.sahil.loan.event.LoanApprovedEvent;
import com.sahil.loan.model.Loan;
import com.sahil.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {

    private final LoanRepository loanRepository;
    private final KafkaTemplate<String, LoanApprovedEvent> kafkaTemplate;

    private static final String LOAN_APPROVED_TOPIC = "loan-approved";

    public Loan applyForLoan(Loan loan) {
        Loan saved = loanRepository.save(loan);
        log.info("Loan application submitted: loanId={}, customerId={}, amount={}",
                saved.getId(), saved.getCustomerId(), saved.getAmount());
        return saved;
    }

    @Cacheable(value = "loans", key = "#id")
    public Loan getLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found: " + id));
    }

    public List<Loan> getLoansByCustomer(Long customerId) {
        return loanRepository.findByCustomerId(customerId);
    }

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    // When a loan is approved → publish Kafka event → repayment service creates installments
    @CacheEvict(value = "loans", key = "#loanId")
    public Loan approveLoan(Long loanId) {
        Loan loan = getLoanById(loanId);

        if (loan.getStatus() != Loan.LoanStatus.PENDING) {
            throw new RuntimeException("Only PENDING loans can be approved. Current status: " + loan.getStatus());
        }

        loan.setStatus(Loan.LoanStatus.APPROVED);
        loan.setDisbursedAt(LocalDateTime.now());
        Loan approved = loanRepository.save(loan);

        // Publish event to Kafka — repayment-service will hear this!
        LoanApprovedEvent event = LoanApprovedEvent.builder()
                .loanId(approved.getId())
                .customerId(approved.getCustomerId())
                .amount(approved.getAmount())
                .interestRate(approved.getInterestRate())
                .tenureMonths(approved.getTenureMonths())
                .build();

        kafkaTemplate.send(LOAN_APPROVED_TOPIC, String.valueOf(loanId), event);
        log.info("Loan approved and event sent to Kafka: loanId={}", loanId);

        return approved;
    }

    @CacheEvict(value = "loans", key = "#loanId")
    public Loan rejectLoan(Long loanId) {
        Loan loan = getLoanById(loanId);
        if (loan.getStatus() != Loan.LoanStatus.PENDING) {
            throw new RuntimeException("Only PENDING loans can be rejected.");
        }
        loan.setStatus(Loan.LoanStatus.REJECTED);
        return loanRepository.save(loan);
    }
}
