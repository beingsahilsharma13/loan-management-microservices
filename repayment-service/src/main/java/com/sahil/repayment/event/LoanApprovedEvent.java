package com.sahil.repayment.event;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor
public class LoanApprovedEvent {
    private Long loanId;
    private Long customerId;
    private BigDecimal amount;
    private Double interestRate;
    private Integer tenureMonths;
    private String customerEmail;
}
