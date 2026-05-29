package com.sahil.loan.event;

import lombok.*;
import java.math.BigDecimal;

// This is the message we send to Kafka when a loan is approved
// Repayment service will listen to this and create installments
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoanApprovedEvent {
    private Long loanId;
    private Long customerId;
    private BigDecimal amount;
    private Double interestRate;
    private Integer tenureMonths;
    private String customerEmail;
}
