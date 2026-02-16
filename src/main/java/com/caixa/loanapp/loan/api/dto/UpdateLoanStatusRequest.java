package com.caixa.loanapp.loan.api.dto;

import com.caixa.loanapp.loan.model.LoanStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLoanStatusRequest {
	@NotNull
	private LoanStatus status;
}
