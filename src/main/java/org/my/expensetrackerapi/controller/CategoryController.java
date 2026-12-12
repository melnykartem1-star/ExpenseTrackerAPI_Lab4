package org.my.expensetrackerapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.category.CategoryRequest;
import org.my.expensetrackerapi.dto.category.CategoryResponse;
import org.my.expensetrackerapi.security.AuthenticatedUser;
import org.my.expensetrackerapi.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(categoryService.getAllCategories(currentUser));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createPersonalCategory(
            @Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.createPersonalCategory(request, currentUser));
    }

    @PostMapping("/global")
    public ResponseEntity<CategoryResponse> createGlobalCategory(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.createGlobalCategory(request));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}