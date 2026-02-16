package com.caixa.loanapp.error;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

	/**
	 * Maps domain exceptions to a consistent error response payload.
	 *
	 * @param ex domain exception
	 * @return error response with HTTP status
	 */
	@ExceptionHandler(LoanServiceException.class)
	public ResponseEntity<ApiErrorResponse> handleLoanServiceException(LoanServiceException ex) {
		log.warn("Loan service error code={} status={} message={}",
				ex.getCode(), ex.getStatus(), ex.getMessage());
		ApiErrorResponse response = new ApiErrorResponse(ex.getCode(), ex.getMessage());
		return ResponseEntity.status(ex.getStatus()).body(response);
	}
}
