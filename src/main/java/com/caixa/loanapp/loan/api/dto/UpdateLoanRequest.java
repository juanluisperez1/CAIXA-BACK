package com.caixa.loanapp.loan.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLoanRequest {
	@NotBlank
	private String applicantName;
	@NotNull
	@Positive
	private BigDecimal amount;
	@NotBlank
	private String currency;
	@NotBlank
	private String documentId;
	@NotNull
	private OffsetDateTime createdAt;
}
