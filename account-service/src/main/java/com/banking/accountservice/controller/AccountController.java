package com.banking.accountservice.controller;

import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.math.BigDecimal;

@Tag(name = "Accounts", description = "Account management APIs")
@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "Create a new account", description = "Creates a new bank account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Account created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping
    private ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(request));
    }

    @Operation(summary = "Get account details", description = "Retrieves an account by its account number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Account found"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable String accountNumber){

        return ResponseEntity.ok(accountService.getAccount(accountNumber));
    }

    @Operation(summary = "Get account balance", description = "Retrieves the balance for a specific account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Balance retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(
            @PathVariable String accountNumber){

        return ResponseEntity.ok(accountService.getBalance(accountNumber));
    }

    @Operation(summary = "Block an account", description = "Blocks an account by its account number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Account blocked successfully"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PutMapping("/{accountNumber}/block")
    public ResponseEntity<String> blockAccount(
            @PathVariable String accountNumber){
        accountService.blockAccount(accountNumber);
        return ResponseEntity.ok("Account blocked Successfully");
    }

    /**
     * Saga  Step 1 - Deduct Balance
     * Called by Transaction Service when transfer is initiated
     */

    @Operation(summary = "Deduct balance", description = "Deducts a specific amount from an account (Saga Step 1)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Balance deducted successfully"),
        @ApiResponse(responseCode = "400", description = "Insufficient funds"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PutMapping("/{accountNumber}/deduct")
    public ResponseEntity<String> deductBalance(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount){

        accountService.deductBalance(accountNumber,amount);
        return ResponseEntity.ok("Balance deducted Successfully");
    }

    /**
     * Saga  Step 4 - Compensating transaction endpoint
     * Called by Transaction Service in two scenarios:
     * 1. Fraud Detected -> refund sender (undo step 1)
     * 2. Transaction completed -> credit receiver
     */

    @Operation(summary = "Credit balance", description = "Credits a specific amount to an account (Saga Compensating Transaction)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Balance credited successfully"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PutMapping("/{accountNumber}/credit")
    public ResponseEntity<String> creditBalance(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount){

        accountService.creditBalance(accountNumber,amount);
        return ResponseEntity.ok("Balance credited Successfully");
    }

}
