package com.sahil.repayment.controller;

import com.sahil.repayment.model.Installment;
import com.sahil.repayment.service.RepaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repayments")
@RequiredArgsConstructor
public class RepaymentController {

    private final RepaymentService repaymentService;

    // Manual repayment — customer pays this installment
    @PostMapping("/pay/{installmentId}")
    public ResponseEntity<Installment> manualPay(
            @PathVariable Long installmentId,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(repaymentService.manualRepayment(installmentId, amount));
    }

    // Manually trigger auto-debit (for testing)
    @PostMapping("/trigger/auto-debit")
    public ResponseEntity<Map<String, String>> triggerAutoDebit() {
        repaymentService.processAutoDebit();
        return ResponseEntity.ok(Map.of("message", "Auto-debit triggered successfully"));
    }

    // Manually trigger auto-strike (for testing)
    @PostMapping("/trigger/auto-strike")
    public ResponseEntity<Map<String, String>> triggerAutoStrike() {
        repaymentService.processAutoStrike();
        return ResponseEntity.ok(Map.of("message", "Auto-strike triggered successfully"));
    }

    @GetMapping("/loan/{loanId}")
    public ResponseEntity<List<Installment>> getByLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(repaymentService.getInstallmentsByLoan(loanId));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Installment>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(repaymentService.getInstallmentsByCustomer(customerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Installment> getById(@PathVariable Long id) {
        return ResponseEntity.ok(repaymentService.getInstallmentById(id));
    }
}
