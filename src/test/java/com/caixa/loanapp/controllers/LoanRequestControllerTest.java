package com.caixa.loanapp.controllers;

import com.caixa.loanapp.loan.api.dto.CreateLoanRequest;
import com.caixa.loanapp.loan.api.dto.LoanRequestResponse;
import com.caixa.loanapp.loan.api.dto.UpdateLoanRequest;
import com.caixa.loanapp.loan.api.dto.UpdateLoanStatusRequest;
import com.caixa.loanapp.loan.model.LoanRequest;
import com.caixa.loanapp.loan.model.LoanStatus;
import com.caixa.loanapp.loan.service.LoanRequestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanRequestControllerTest {

	@Mock
	private LoanRequestService loanRequestService;

	@InjectMocks
	private LoanRequestController controller;

	@Test
	void createReturnsCreatedStatus() {
		CreateLoanRequest request = new CreateLoanRequest("Ana", BigDecimal.valueOf(1000), "EUR", "A1", OffsetDateTime.now(ZoneOffset.UTC));
		LoanRequest stored = new LoanRequest(
				UUID.randomUUID(),
				request.getApplicantName(),
				request.getAmount(),
				request.getCurrency(),
				request.getDocumentId(),
				request.getCreatedAt(),
				LoanStatus.PENDING
		);
		when(loanRequestService.create(request)).thenReturn(stored);

		ResponseEntity<LoanRequestResponse> response = controller.create(request);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(stored.getId(), response.getBody().getId());
	}

	@Test
	void listReturnsOk() {
		LoanRequest stored = new LoanRequest(
				UUID.randomUUID(),
				"Luis",
				BigDecimal.valueOf(5000),
				"EUR",
				"B2",
				OffsetDateTime.now(ZoneOffset.UTC),
				LoanStatus.PENDING
		);
		when(loanRequestService.list()).thenReturn(List.of(stored));

		ResponseEntity<List<LoanRequestResponse>> response = controller.list();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(1, response.getBody().size());
	}

	@Test
	void getReturnsOk() {
		LoanRequest stored = new LoanRequest(
				UUID.randomUUID(),
				"Maria",
				BigDecimal.valueOf(2500),
				"EUR",
				"C3",
				OffsetDateTime.now(ZoneOffset.UTC),
				LoanStatus.PENDING
		);
		when(loanRequestService.get(stored.getId())).thenReturn(stored);

		ResponseEntity<LoanRequestResponse> response = controller.get(stored.getId());

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(stored.getDocumentId(), response.getBody().getDocumentId());
	}

	@Test
	void updateStatusReturnsOk() {
		UUID id = UUID.randomUUID();
		LoanRequest updated = new LoanRequest(
				id,
				"Ana",
				BigDecimal.valueOf(1500),
				"EUR",
				"A1",
				OffsetDateTime.now(ZoneOffset.UTC),
				LoanStatus.APPROVED
		);
		UpdateLoanStatusRequest request = new UpdateLoanStatusRequest(LoanStatus.APPROVED);
		when(loanRequestService.updateStatus(id, LoanStatus.APPROVED)).thenReturn(updated);

		ResponseEntity<LoanRequestResponse> response = controller.updateStatus(id, request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(LoanStatus.APPROVED, response.getBody().getStatus());
	}

	@Test
	void updateReturnsOk() {
		UUID id = UUID.randomUUID();
		UpdateLoanRequest request = new UpdateLoanRequest(
				"Ana Update",
				BigDecimal.valueOf(2000),
				"EUR",
				"X9",
				OffsetDateTime.now(ZoneOffset.UTC)
		);
		LoanRequest updated = new LoanRequest(
				id,
				request.getApplicantName(),
				request.getAmount(),
				request.getCurrency(),
				request.getDocumentId(),
				request.getCreatedAt(),
				LoanStatus.PENDING
		);
		when(loanRequestService.update(id, request)).thenReturn(updated);

		ResponseEntity<LoanRequestResponse> response = controller.update(id, request);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals("Ana Update", response.getBody().getApplicantName());
	}

	@Test
	void deleteReturnsNoContent() {
		UUID id = UUID.randomUUID();

		controller.delete(id);

		verify(loanRequestService).delete(id);
	}
}
