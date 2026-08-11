package com.banking.accountservice.dto;

import com.banking.accountservice.entity.AccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body to create a new account")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @Schema(description = "Full name of the account holder", example = "John Doe")
    @NotBlank(message = "Account holder name is required")
    private String accountHolderName;

    @Schema(description = "Email address of the account holder", example = "john.doe@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "Phone number of the account holder", example = "+1234567890")
    @NotBlank(message = "Phone is required")
    private String phone;

    @Schema(description = "Type of account (e.g., SAVINGS, CURRENT)", example = "SAVINGS")
    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @Schema(description = "Initial deposit amount", example = "1000.00")
    @NotNull(message = "Initial deposit is required")
    @Positive(message = "Initial deposit must be positive")
    private BigDecimal initialDeposit;
}
