package org.my.expensetrackerapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.account.AccountRequest;
import org.my.expensetrackerapi.dto.account.AccountResponse;
import org.my.expensetrackerapi.dto.account.DepositRequest;
import org.my.expensetrackerapi.security.AuthenticatedUser;
import org.my.expensetrackerapi.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(request, currentUser));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<AccountResponse> getAccountByUserId(
            @PathVariable Long userId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(accountService.getAccountByUserId(userId, currentUser));
    }

    @PostMapping("/{userId}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable Long userId,
            @Valid @RequestBody DepositRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(accountService.deposit(userId, request, currentUser));
    }
}