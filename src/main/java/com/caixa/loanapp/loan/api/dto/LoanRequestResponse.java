package com.caixa.loanapp.loan.api.dto;

import com.caixa.loanapp.loan.model.LoanStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class LoanRequestResponse {
	private final UUID id;
	private final String applicantName;
	private final BigDecimal amount;
	private final String currency;
	private final String documentId;
	private final OffsetDateTime createdAt;
	private final LoanStatus status;
}
