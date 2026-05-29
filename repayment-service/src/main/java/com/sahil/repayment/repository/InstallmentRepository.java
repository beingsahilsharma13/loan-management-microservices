package com.sahil.repayment.repository;

import com.sahil.repayment.model.Installment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {
    List<Installment> findByLoanId(Long loanId);
    List<Installment> findByCustomerId(Long customerId);
    List<Installment> findByStatus(Installment.InstallmentStatus status);
    // Find all installments that are PENDING and overdue (for auto-strike)
    List<Installment> findByStatusAndDueDateBefore(Installment.InstallmentStatus status, LocalDate date);
    // Find all installments due today (for auto-debit)
    List<Installment> findByStatusAndDueDate(Installment.InstallmentStatus status, LocalDate date);
}
