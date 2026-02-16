package com.caixa.loanapp.loan.service;

import com.caixa.loanapp.error.ErrorCode;
import com.caixa.loanapp.error.LoanServiceException;
import com.caixa.loanapp.loan.api.dto.CreateLoanRequest;
import com.caixa.loanapp.loan.api.dto.UpdateLoanRequest;
import com.caixa.loanapp.loan.model.LoanRequest;
import com.caixa.loanapp.loan.model.LoanStatus;
import com.caixa.loanapp.loan.repository.LoanRequestRepository;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

class LoanRequestServiceTest {

	@Test
	void createStoresRequestWithPendingStatus() {
		LoanRequestService service = buildServiceWithInMemoryRepository();
		CreateLoanRequest request = Instancio.of(CreateLoanRequest.class)
				.ignore(org.instancio.Select.field(CreateLoanRequest::getCreatedAt))
				.create();
		request = new CreateLoanRequest(
				request.getApplicantName(),
				request.getAmount(),
				request.getCurrency(),
				request.getDocumentId(),
				OffsetDateTime.now(ZoneOffset.UTC)
		);

		LoanRequest created = service.create(request);

		assertEquals(LoanStatus.PENDING, created.getStatus());
		assertEquals(request.getApplicantName(), created.getApplicantName());
		assertEquals(request.getAmount(), created.getAmount());
	}

	@Test
	void listReturnsItemsSortedByCreatedAt() {
		LoanRequestService service = buildServiceWithInMemoryRepository();
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
		CreateLoanRequest older = new CreateLoanRequest("Ana", Instancio.create(java.math.BigDecimal.class), "EUR", "A1", now.minusDays(1));
		CreateLoanRequest newer = new CreateLoanRequest("Luis", Instancio.create(java.math.BigDecimal.class), "EUR", "B2", now);

		LoanRequest first = service.create(newer);
		LoanRequest second = service.create(older);

		List<LoanRequest> result = service.list();

		assertEquals(2, result.size());
		assertEquals(second.getId(), result.get(0).getId());
		assertEquals(first.getId(), result.get(1).getId());
	}

	@Test
	void updateStatusEnforcesTransitions() {
		LoanRequestService service = buildServiceWithInMemoryRepository();
		CreateLoanRequest request = new CreateLoanRequest("Ana", Instancio.create(java.math.BigDecimal.class), "EUR", "A1", OffsetDateTime.now(ZoneOffset.UTC));
		LoanRequest created = service.create(request);

		LoanRequest approved = service.updateStatus(created.getId(), LoanStatus.APPROVED);
		assertEquals(LoanStatus.APPROVED, approved.getStatus());

		LoanRequest cancelled = service.updateStatus(created.getId(), LoanStatus.CANCELLED);
		assertEquals(LoanStatus.CANCELLED, cancelled.getStatus());

		LoanServiceException ex = assertThrows(LoanServiceException.class, () -> service.updateStatus(created.getId(), LoanStatus.REJECTED));
		assertEquals(ErrorCode.INVALID_STATUS_TRANSITION, ex.getCode());
	}

	@Test
	void getThrowsWhenNotFound() {
		LoanRequestService service = buildServiceWithInMemoryRepository();
		UUID id = UUID.randomUUID();

		LoanServiceException ex = assertThrows(LoanServiceException.class, () -> service.get(id));

		assertEquals(ErrorCode.LOAN_NOT_FOUND, ex.getCode());
		assertTrue(ex.getMessage().contains("not found"));
	}

	@Test
	void updateReplacesLoanDataAndPreservesStatus() {
		LoanRequestService service = buildServiceWithInMemoryRepository();
		CreateLoanRequest createRequest = new CreateLoanRequest("Ana", Instancio.create(java.math.BigDecimal.class), "EUR", "A1", OffsetDateTime.now(ZoneOffset.UTC));
		LoanRequest created = service.create(createRequest);

		UpdateLoanRequest updateRequest = new UpdateLoanRequest(
				"Nuevo Nombre",
				Instancio.create(java.math.BigDecimal.class),
				"USD",
				"DOC-99",
				OffsetDateTime.now(ZoneOffset.UTC).minusHours(2)
		);

		LoanRequest updated = service.update(created.getId(), updateRequest);

		assertEquals("Nuevo Nombre", updated.getApplicantName());
		assertEquals("USD", updated.getCurrency());
		assertEquals("DOC-99", updated.getDocumentId());
		assertEquals(LoanStatus.PENDING, updated.getStatus());
	}

	@Test
	void deleteRemovesExistingLoan() {
		LoanRequestService service = buildServiceWithInMemoryRepository();
		CreateLoanRequest request = new CreateLoanRequest("Ana", Instancio.create(java.math.BigDecimal.class), "EUR", "A1", OffsetDateTime.now(ZoneOffset.UTC));
		LoanRequest created = service.create(request);

		service.delete(created.getId());

		LoanServiceException ex = assertThrows(LoanServiceException.class, () -> service.get(created.getId()));
		assertEquals(ErrorCode.LOAN_NOT_FOUND, ex.getCode());
	}

	private LoanRequestService buildServiceWithInMemoryRepository() {
		Map<UUID, LoanRequest> storage = new HashMap<>();
		LoanRequestRepository repository = mock(LoanRequestRepository.class);

		when(repository.save(any(LoanRequest.class))).thenAnswer(invocation -> {
			LoanRequest request = invocation.getArgument(0);
			storage.put(request.getId(), request);
			return request;
		});
		when(repository.findAll()).thenAnswer(invocation -> storage.values().stream()
				.sorted(Comparator.comparing(LoanRequest::getCreatedAt))
				.collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
		when(repository.findById(any(UUID.class))).thenAnswer(invocation -> {
			UUID id = invocation.getArgument(0);
			return Optional.ofNullable(storage.get(id));
		});
		doAnswer(invocation -> {
			UUID id = invocation.getArgument(0);
			storage.remove(id);
			return null; 
		}).when(repository).deleteById(any(UUID.class));

		return new LoanRequestService(repository);
	}
}
