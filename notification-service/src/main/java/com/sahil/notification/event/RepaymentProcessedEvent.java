package com.sahil.notification.event;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor
public class RepaymentProcessedEvent {
    private Long installmentId;
    private Long loanId;
    private Long customerId;
    private BigDecimal amount;
    private String paymentType;
    private String status;
}
