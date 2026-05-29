package com.sahil.repayment.event;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RepaymentProcessedEvent {
    private Long installmentId;
    private Long loanId;
    private Long customerId;
    private BigDecimal amount;
    private String paymentType;   // MANUAL, AUTO_STRIKE, AUTO_DEBIT
    private String status;
}
