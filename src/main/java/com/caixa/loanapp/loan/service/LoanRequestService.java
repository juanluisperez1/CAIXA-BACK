package com.caixa.loanapp.loan.service;

import com.caixa.loanapp.error.ErrorCode;
import com.caixa.loanapp.error.LoanServiceException;
import com.caixa.loanapp.loan.api.dto.CreateLoanRequest;
import com.caixa.loanapp.loan.api.dto.UpdateLoanRequest;
import com.caixa.loanapp.loan.model.LoanRequest;
import com.caixa.loanapp.loan.model.LoanStatus;
import com.caixa.loanapp.loan.repository.LoanRequestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class LoanRequestService {
	private final LoanRequestRepository repository;

	public LoanRequestService(LoanRequestRepository repository) {
		this.repository = repository;
	}

	/**
	 * Creates and stores a new loan request with status PENDING.
	 *
	 * @param request input payload
	 * @return stored loan request
	 */
	public LoanRequest create(CreateLoanRequest request) {
		UUID id = UUID.randomUUID();
		LoanRequest loanRequest = new LoanRequest(
				id,
				request.getApplicantName(),
				request.getAmount(),
				request.getCurrency(),
				request.getDocumentId(),
				request.getCreatedAt(),
				LoanStatus.PENDING
		);
		repository.save(loanRequest);
		log.debug("Stored loan request id={}", id);
		return loanRequest;
	}

	/**
	 * Lists all loan requests sorted by creation time.
	 *
	 * @return list of loan requests
	 */
	@Transactional(readOnly = true)
	public List<LoanRequest> list() {
		List<LoanRequest> items = repository.findAll().stream()
				.sorted(Comparator.comparing(LoanRequest::getCreatedAt))
				.toList();
		log.debug("Listing loan requests count={}", items.size());
		return items;
	}

	/**
	 * Retrieves a loan request by id.
	 *
	 * @param id loan request id
	 * @return loan request
	 */
	@Transactional(readOnly = true)
	public LoanRequest get(UUID id) {
		LoanRequest loanRequest = repository.findById(id).orElse(null);
		if (loanRequest == null) {
			log.warn("Loan request not found id={}", id);
			throw new LoanServiceException(
					HttpStatus.NOT_FOUND,
					ErrorCode.LOAN_NOT_FOUND,
					"Loan request not found"
			);
		}
		return loanRequest;
	}

	/**
	 * Updates the status of a loan request after validating allowed transitions.
	 *
	 * @param id loan request id
	 * @param newStatus target status
	 * @return updated loan request
	 */
	public LoanRequest updateStatus(UUID id, LoanStatus newStatus) {
		LoanRequest existing = get(id);
		if (!isValidTransition(existing.getStatus(), newStatus)) {
			log.warn("Invalid status transition id={} from={} to={}", id, existing.getStatus(), newStatus);
			throw new LoanServiceException(
					HttpStatus.CONFLICT,
					ErrorCode.INVALID_STATUS_TRANSITION,
					"Invalid status transition from " + existing.getStatus() + " to " + newStatus
			);
		}
		existing.setStatus(newStatus);
		// Persist status change in the database.
		LoanRequest updated = repository.save(existing);
		log.info("Loan status updated id={} status={}", id, newStatus);
		return updated;
	}

	/**
	 * Updates the loan data fields and preserves current status.
	 *
	 * @param id loan request id
	 * @param request new loan data
	 * @return updated loan request
	 */
	public LoanRequest update(UUID id, UpdateLoanRequest request) {
		LoanRequest existing = get(id);
		existing.setApplicantName(request.getApplicantName());
		existing.setAmount(request.getAmount());
		existing.setCurrency(request.getCurrency());
		existing.setDocumentId(request.getDocumentId());
		existing.setCreatedAt(request.getCreatedAt());
		LoanRequest updated = repository.save(existing);
		log.info("Loan request updated id={}", id);
		return updated;
	}

	/**
	 * Deletes a loan request by id.
	 *
	 * @param id loan request id
	 */
	public void delete(UUID id) {
		LoanRequest existing = get(id);
		repository.deleteById(existing.getId());
		log.info("Loan request deleted id={}", id);
	}

	private boolean isValidTransition(LoanStatus current, LoanStatus next) {
		// Enforce a simple state machine for loan status.
		if (current == LoanStatus.PENDING) {
			return next == LoanStatus.APPROVED || next == LoanStatus.REJECTED;
		}
		if (current == LoanStatus.APPROVED) {
			return next == LoanStatus.CANCELLED;
		}
		return false;
	}
}
