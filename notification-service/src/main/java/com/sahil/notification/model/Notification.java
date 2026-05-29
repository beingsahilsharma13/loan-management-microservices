package com.sahil.notification.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "loan_id")
    private Long loanId;

    private String message;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(name = "sent_at")
    @Builder.Default
    private LocalDateTime sentAt = LocalDateTime.now();

    public enum NotificationType {
        LOAN_APPROVED, LOAN_REJECTED,
        REPAYMENT_MANUAL, REPAYMENT_AUTO_DEBIT, REPAYMENT_AUTO_STRIKE
    }
}
