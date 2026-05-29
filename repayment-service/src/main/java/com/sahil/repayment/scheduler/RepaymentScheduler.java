package com.sahil.repayment.scheduler;

import com.sahil.repayment.service.RepaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RepaymentScheduler {

    private final RepaymentService repaymentService;

    // Every day at 9:00 AM — auto-debit due installments
    // cron = "second minute hour day month weekday"
    @Scheduled(cron = "0 0 9 * * *")
    public void runAutoDebit() {
        log.info("Scheduler: Running Auto-Debit job...");
        repaymentService.processAutoDebit();
    }

    // Every day at midnight — auto-strike overdue installments
    @Scheduled(cron = "0 0 0 * * *")
    public void runAutoStrike() {
        log.info("Scheduler: Running Auto-Strike job...");
        repaymentService.processAutoStrike();
    }
}
