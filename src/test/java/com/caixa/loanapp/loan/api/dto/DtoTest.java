package com.caixa.loanapp.loan.api.dto;

import com.caixa.loanapp.loan.model.LoanStatus;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DtoTest {

	@Test
	void createLoanRequestGetters() {
		String name = Instancio.create(String.class);
		BigDecimal amount = Instancio.create(BigDecimal.class);
		String currency = Instancio.create(String.class);
		String documentId = Instancio.create(String.class);
		OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);

		CreateLoanRequest dto = new CreateLoanRequest(name, amount, currency, documentId, createdAt);

		assertEquals(name, dto.getApplicantName());
		assertEquals(amount, dto.getAmount());
		assertEquals(currency, dto.getCurrency());
		assertEquals(documentId, dto.getDocumentId());
		assertEquals(createdAt, dto.getCreatedAt());
	}

	@Test
	void updateLoanStatusRequestGetters() {
		LoanStatus status = Instancio.create(LoanStatus.class);

		UpdateLoanStatusRequest dto = new UpdateLoanStatusRequest(status);

		assertEquals(status, dto.getStatus());
	}

	@Test
	void loanRequestResponseGetters() {
		UUID id = UUID.randomUUID();
		String name = Instancio.create(String.class);
		BigDecimal amount = Instancio.create(BigDecimal.class);
		String currency = Instancio.create(String.class);
		String documentId = Instancio.create(String.class);
		OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);
		LoanStatus status = Instancio.create(LoanStatus.class);

		LoanRequestResponse dto = new LoanRequestResponse(
				id,
				name,
				amount,
				currency,
				documentId,
				createdAt,
				status
		);

		assertEquals(id, dto.getId());
		assertEquals(name, dto.getApplicantName());
		assertEquals(amount, dto.getAmount());
		assertEquals(currency, dto.getCurrency());
		assertEquals(documentId, dto.getDocumentId());
		assertEquals(createdAt, dto.getCreatedAt());
		assertEquals(status, dto.getStatus());
	}
}
