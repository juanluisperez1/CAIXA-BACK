package com.caixa.loanapp.controllers;

import com.caixa.loanapp.loan.api.dto.CreateLoanRequest;
import com.caixa.loanapp.loan.api.dto.LoanRequestResponse;
import com.caixa.loanapp.loan.api.dto.UpdateLoanRequest;
import com.caixa.loanapp.loan.api.dto.UpdateLoanStatusRequest;
import com.caixa.loanapp.loan.model.LoanRequest;
import com.caixa.loanapp.loan.service.LoanRequestService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/loans")
public class LoanRequestController {
	private final LoanRequestService loanRequestService;

	public LoanRequestController(LoanRequestService loanRequestService) {
		this.loanRequestService = loanRequestService;
	}

	/**
	 * Creates a new loan request.
	 *
	 * @param request input payload
	 * @return created loan request
	 */
	@PostMapping
	public ResponseEntity<LoanRequestResponse> create(@Valid @RequestBody CreateLoanRequest request) {
		log.info("Creating loan request for documentId={} amount={} currency={}",
				request.getDocumentId(), request.getAmount(), request.getCurrency());
		LoanRequestResponse response = toResponse(loanRequestService.create(request));
		log.info("Loan request created with id={}", response.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Lists all loan requests ordered by creation time.
	 *
	 * @return list of loan requests
	 */
	@GetMapping
	public ResponseEntity<List<LoanRequestResponse>> list() {
		log.info("Listing loan requests");
		List<LoanRequestResponse> responses = loanRequestService.list().stream()
				.map(LoanRequestController::toResponse)
				.toList();
		log.info("Loan requests found count={}", responses.size());
		return ResponseEntity.ok(responses);
	}

	/**
	 * Retrieves a loan request by id.
	 *
	 * @param id loan request id
	 * @return loan request
	 */
	@GetMapping("/{id}")
	public ResponseEntity<LoanRequestResponse> get(@PathVariable UUID id) {
		log.info("Fetching loan request id={}", id);
		return ResponseEntity.ok(toResponse(loanRequestService.get(id)));
	}

	/**
	 * Updates the status of an existing loan request.
	 *
	 * @param id loan request id
	 * @param request new status payload
	 * @return updated loan request
	 */
	@PatchMapping("/{id}/status")
	public ResponseEntity<LoanRequestResponse> updateStatus(
			@PathVariable UUID id,
			@Valid @RequestBody UpdateLoanStatusRequest request
	) {
		log.info("Updating loan status id={} newStatus={}", id, request.getStatus());
		return ResponseEntity.ok(toResponse(loanRequestService.updateStatus(id, request.getStatus())));
	}

	/**
	 * Updates loan request data preserving current status.
	 *
	 * @param id loan request id
	 * @param request new loan request payload
	 * @return updated loan request
	 */
	@PutMapping("/{id}")
	public ResponseEntity<LoanRequestResponse> update(
			@PathVariable UUID id,
			@Valid @RequestBody UpdateLoanRequest request
	) {
		log.info("Updating loan request id={}", id);
		return ResponseEntity.ok(toResponse(loanRequestService.update(id, request)));
	}

	/**
	 * Deletes a loan request by id.
	 *
	 * @param id loan request id
	 */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id) {
		log.info("Deleting loan request id={}", id);
		loanRequestService.delete(id);
	}

	private static LoanRequestResponse toResponse(LoanRequest loanRequest) {
		// Keep response mapping centralized to avoid drift across endpoints.
		return new LoanRequestResponse(
				loanRequest.getId(),
				loanRequest.getApplicantName(),
				loanRequest.getAmount(),
				loanRequest.getCurrency(),
				loanRequest.getDocumentId(),
				loanRequest.getCreatedAt(),
				loanRequest.getStatus()
		);
	}
}
