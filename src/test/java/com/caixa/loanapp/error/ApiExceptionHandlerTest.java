package com.caixa.loanapp.error;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApiExceptionHandlerTest {

	@Test
	void mapsLoanServiceExceptionToResponseEntity() {
		ApiExceptionHandler handler = new ApiExceptionHandler();
		LoanServiceException ex = new LoanServiceException(
				HttpStatus.NOT_FOUND,
				ErrorCode.LOAN_NOT_FOUND,
				"Loan request not found"
		);

		ResponseEntity<ApiErrorResponse> response = handler.handleLoanServiceException(ex);

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(ErrorCode.LOAN_NOT_FOUND, response.getBody().getCode());
		assertEquals("Loan request not found", response.getBody().getMessage());
	}
}
