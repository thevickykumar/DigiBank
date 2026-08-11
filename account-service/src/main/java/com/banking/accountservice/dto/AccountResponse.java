package com.banking.accountservice.dto;

import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing account details")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponse {

    @Schema(description = "Unique internal ID of the account")
    private String id;
    @Schema(description = "Generated account number", example = "ACC-123456789")
    private String accountNumber;
    @Schema(description = "Full name of the account holder", example = "John Doe")
    private String accountHolderName;
    @Schema(description = "Email address of the account holder", example = "john.doe@example.com")
    private String email;
    @Schema(description = "Phone number of the account holder", example = "+1234567890")
    private String phone;
    @Schema(description = "Type of account (e.g., SAVINGS, CURRENT)", example = "SAVINGS")
    private AccountType accountType;
    @Schema(description = "Current status of the account (e.g., ACTIVE, BLOCKED)", example = "ACTIVE")
    private AccountStatus status;
    @Schema(description = "Current balance of the account", example = "1000.00")
    private BigDecimal balance;
    @Schema(description = "Maximum allowed daily transaction limit")
    private BigDecimal dailyTransactionLimit;
    @Schema(description = "Timestamp when the account was created")
    private LocalDateTime createdAt;
}
