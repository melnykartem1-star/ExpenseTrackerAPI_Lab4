package org.my.expensetrackerapi.service;

import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.category.CategoryRequest;
import org.my.expensetrackerapi.dto.category.CategoryResponse;
import org.my.expensetrackerapi.exception.NotFoundException;
import org.my.expensetrackerapi.mapper.CategoryMapper;
import org.my.expensetrackerapi.repository.CategoryRepository;
import org.my.expensetrackerapi.repository.UserRepository;
import org.my.expensetrackerapi.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponse createPersonalCategory(CategoryRequest request, AuthenticatedUser currentUser) {
        var owner = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + currentUser.id()));
        var category = categoryMapper.toEntity(request);
        category.setUser(owner);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse createGlobalCategory(CategoryRequest request) {
        var category = categoryMapper.toEntity(request);
        category.setUser(null);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(AuthenticatedUser currentUser) {
        var categories = currentUser.isUser()
                ? categoryRepository.findVisibleForUser(currentUser.id())
                : categoryRepository.findAll();

        return categories.stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new NotFoundException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
}