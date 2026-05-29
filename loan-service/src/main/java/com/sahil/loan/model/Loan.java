package com.sahil.loan.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Loan implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer ID required")
    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @NotNull @DecimalMin("1000.0")
    private BigDecimal amount;

    @Column(name = "interest_rate")
    @Builder.Default
    private Double interestRate = 12.0;   // 12% per annum default

    @NotNull @Min(1) @Max(360)
    @Column(name = "tenure_months")
    private Integer tenureMonths;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LoanStatus status = LoanStatus.PENDING;

    private String purpose;

    @Column(name = "disbursed_at")
    private LocalDateTime disbursedAt;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum LoanStatus {
        PENDING,    // Just applied, waiting for approval
        APPROVED,   // Approved, money will be given
        REJECTED,   // Application rejected
        ACTIVE,     // Money given, repayments ongoing
        CLOSED      // All repayments done
    }
}
