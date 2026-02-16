package com.caixa.loanapp.error;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiErrorResponse {
	private final ErrorCode code;
	private final String message;
}
