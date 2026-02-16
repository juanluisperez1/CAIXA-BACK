package com.caixa.loanapp.loan.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequest {
	@Id
	@Column(nullable = false)
	private UUID id;
	@Column(nullable = false)
	private String applicantName;
	@Column(nullable = false)
	private BigDecimal amount;
	@Column(nullable = false)
	private String currency;
	@Column(nullable = false)
	private String documentId;
	@Column(nullable = false)
	private OffsetDateTime createdAt;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private LoanStatus status;
}
