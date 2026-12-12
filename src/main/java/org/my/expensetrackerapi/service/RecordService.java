package org.my.expensetrackerapi.service;

import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.record.RecordRequest;
import org.my.expensetrackerapi.dto.record.RecordResponse;
import org.my.expensetrackerapi.exception.BadRequestException;
import org.my.expensetrackerapi.exception.InsufficientFundsException;
import org.my.expensetrackerapi.exception.NotFoundException;
import org.my.expensetrackerapi.mapper.RecordMapper;
import org.my.expensetrackerapi.repository.AccountRepository;
import org.my.expensetrackerapi.repository.CategoryRepository;
import org.my.expensetrackerapi.repository.RecordRepository;
import org.my.expensetrackerapi.repository.UserRepository;
import org.my.expensetrackerapi.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecordService {
    private final RecordRepository recordRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final RecordMapper recordMapper;

    @Transactional
    public RecordResponse createRecord(RecordRequest request, AuthenticatedUser currentUser) {
        if (currentUser.isUser() && !currentUser.id().equals(request.userId())) {
            throw new NotFoundException("User not found with id: " + request.userId());
        }

        var user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + request.userId()));
        var category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found with id: " + request.categoryId()));

        if (currentUser.isUser() && category.getUser() != null && !category.getUser().getId().equals(currentUser.id())) {
            throw new NotFoundException("Category not found with id: " + request.categoryId());
        }

        var account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new InsufficientFundsException("User has no active account"));

        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException("Insufficient account balance");
        }

        account.setBalance(account.getBalance().subtract(request.amount()));
        accountRepository.save(account);

        var record = recordMapper.toEntity(request);
        record.setUser(user);
        record.setCategory(category);

        var saved = recordRepository.save(record);
        return recordMapper.toResponseWithBalance(saved, account.getBalance());
    }

    @Transactional(readOnly = true)
    public RecordResponse getRecordById(Long id, AuthenticatedUser currentUser) {
        var record = recordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Record not found with id: " + id));

        if (currentUser.isUser() && !record.getUser().getId().equals(currentUser.id())) {
            throw new NotFoundException("Record not found with id: " + id);
        }
        return recordMapper.toResponse(record);
    }

    @Transactional
    public void deleteRecord(Long id, AuthenticatedUser currentUser) {
        var record = recordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Record not found with id: " + id));

        if (currentUser.isUser() && !record.getUser().getId().equals(currentUser.id())) {
            throw new NotFoundException("Record not found with id: " + id);
        }
        recordRepository.delete(record);
    }

    @Transactional(readOnly = true)
    public List<RecordResponse> getFilteredRecords(Long userId, Long categoryId, AuthenticatedUser currentUser) {
        if (userId == null && categoryId == null) {
            throw new BadRequestException(
                    "At least one query parameter ('user_id' or 'category_id') is required for filtration"
            );
        }

        Long effectiveUserId = userId;
        if (currentUser.isUser()) {
            if (userId != null && !userId.equals(currentUser.id())) {
                throw new NotFoundException("User not found with id: " + userId);
            }
            effectiveUserId = currentUser.id();
        }

        return recordRepository.findByFilters(effectiveUserId, categoryId).stream()
                .map(recordMapper::toResponse)
                .toList();
    }
}