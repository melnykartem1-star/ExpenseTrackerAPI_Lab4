package org.my.expensetrackerapi.service;

import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.account.AccountRequest;
import org.my.expensetrackerapi.dto.account.AccountResponse;
import org.my.expensetrackerapi.dto.account.DepositRequest;
import org.my.expensetrackerapi.entity.Account;
import org.my.expensetrackerapi.exception.BadRequestException;
import org.my.expensetrackerapi.exception.NotFoundException;
import org.my.expensetrackerapi.mapper.AccountMapper;
import org.my.expensetrackerapi.repository.AccountRepository;
import org.my.expensetrackerapi.repository.UserRepository;
import org.my.expensetrackerapi.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountMapper accountMapper;

    @Transactional
    public AccountResponse createAccount(AccountRequest request, AuthenticatedUser currentUser) {
        if (currentUser.isUser() && !currentUser.id().equals(request.userId())) {
            throw new NotFoundException("User not found with id: " + request.userId());
        }
        var user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + request.userId()));

        if (accountRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("Account already exists for user_id: " + user.getId());
        }

        BigDecimal initialBalance = request.initialBalance() != null ? request.initialBalance() : BigDecimal.ZERO;
        var account = Account.builder()
                .user(user)
                .balance(initialBalance)
                .build();

        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountByUserId(Long userId, AuthenticatedUser currentUser) {
        if (currentUser.isUser() && !currentUser.id().equals(userId)) {
            throw new NotFoundException("Account not found for user_id: " + userId);
        }
        return accountRepository.findByUserId(userId)
                .map(accountMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Account not found for user_id: " + userId));
    }

    @Transactional
    public AccountResponse deposit(Long userId, DepositRequest request, AuthenticatedUser currentUser) {
        if (currentUser.isUser() && !currentUser.id().equals(userId)) {
            throw new NotFoundException("Account not found for user_id: " + userId);
        }
        var account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Account not found for user_id: " + userId));

        account.setBalance(account.getBalance().add(request.amount()));
        return accountMapper.toResponse(accountRepository.save(account));
    }
}