package com.caixa.loanapp.loan.repository;

import com.caixa.loanapp.loan.model.LoanRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LoanRequestRepository extends JpaRepository<LoanRequest, UUID> {
}
