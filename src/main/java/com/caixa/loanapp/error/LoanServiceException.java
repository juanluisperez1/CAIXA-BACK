package com.caixa.loanapp.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class LoanServiceException extends RuntimeException {
	private final HttpStatus status;
	private final ErrorCode code;

	public LoanServiceException(HttpStatus status, ErrorCode code, String message) {
		super(message);
		this.status = status;
		this.code = code;
	}
}
