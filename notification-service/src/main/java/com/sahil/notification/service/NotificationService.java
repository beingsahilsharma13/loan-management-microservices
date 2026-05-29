package com.sahil.notification.service;

import com.sahil.notification.event.*;
import com.sahil.notification.model.Notification;
import com.sahil.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    // ── Listen: Loan Approved ───────────────────────────────────
    @KafkaListener(topics = "loan-approved", groupId = "notification-group")
    public void onLoanApproved(LoanApprovedEvent event) {
        String msg = String.format(
            "Congratulations! Your loan of Rs %.2f has been approved. " +
            "Your EMI will be auto-calculated for %d months at %.1f%% interest.",
            event.getAmount(), event.getTenureMonths(), event.getInterestRate()
        );

        saveAndSend(event.getCustomerId(), event.getLoanId(),
                    msg, Notification.NotificationType.LOAN_APPROVED);

        log.info("Notification sent: LOAN_APPROVED for customerId={}", event.getCustomerId());
    }

    // ── Listen: Repayment Processed ────────────────────────────
    @KafkaListener(topics = "repayment-processed", groupId = "notification-group")
    public void onRepaymentProcessed(RepaymentProcessedEvent event) {
        String msg;
        Notification.NotificationType type;

        switch (event.getPaymentType()) {
            case "MANUAL" -> {
                msg = String.format("Payment received! Rs %.2f paid for installment #%d. Thank you!",
                        event.getAmount(), event.getInstallmentId());
                type = Notification.NotificationType.REPAYMENT_MANUAL;
            }
            case "AUTO_DEBIT" -> {
                msg = String.format("Auto-debit successful! Rs %.2f debited for installment #%d.",
                        event.getAmount(), event.getInstallmentId());
                type = Notification.NotificationType.REPAYMENT_AUTO_DEBIT;
            }
            case "AUTO_STRIKE" -> {
                msg = String.format("ALERT! Installment #%d of Rs %.2f is overdue and has been struck off. " +
                        "Please contact support immediately.",
                        event.getInstallmentId(), event.getAmount());
                type = Notification.NotificationType.REPAYMENT_AUTO_STRIKE;
            }
            default -> {
                msg = "Repayment update for loan #" + event.getLoanId();
                type = Notification.NotificationType.REPAYMENT_MANUAL;
            }
        }

        saveAndSend(event.getCustomerId(), event.getLoanId(), msg, type);
        log.info("Notification sent: {} for customerId={}", event.getPaymentType(), event.getCustomerId());
    }

    public List<Notification> getNotificationsForCustomer(Long customerId) {
        return notificationRepository.findByCustomerIdOrderBySentAtDesc(customerId);
    }

    private void saveAndSend(Long customerId, Long loanId, String message, Notification.NotificationType type) {
        Notification notification = Notification.builder()
                .customerId(customerId)
                .loanId(loanId)
                .message(message)
                .type(type)
                .build();
        notificationRepository.save(notification);
        // In real world: send email/SMS/push notification here
        log.info("Notification saved & sent: [{}] {}", type, message);
    }
}
