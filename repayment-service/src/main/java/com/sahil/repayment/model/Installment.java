package com.sahil.repayment.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "installments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Installment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loan_id", nullable = false)
    private Long loanId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "installment_number")
    private Integer installmentNumber;   // e.g. 1st EMI, 2nd EMI...

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private BigDecimal amount;           // EMI amount

    @Column(name = "paid_amount")
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private InstallmentStatus status = InstallmentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type")
    private PaymentType paymentType;     // How it was paid

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum InstallmentStatus {
        PENDING,        // Not yet paid
        PAID,           // Paid by customer manually
        OVERDUE,        // Due date passed, not paid
        AUTO_STRUCK,    // Written off (auto-strike)
        AUTO_DEBITED    // Auto deducted from customer account
    }

    public enum PaymentType {
        MANUAL,         // Customer paid on their own
        AUTO_STRIKE,    // System struck off the installment
        AUTO_DEBIT      // System auto-debited from account
    }
}
