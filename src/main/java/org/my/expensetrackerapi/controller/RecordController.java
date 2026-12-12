package org.my.expensetrackerapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.record.RecordRequest;
import org.my.expensetrackerapi.dto.record.RecordResponse;
import org.my.expensetrackerapi.service.RecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/record")
@RequiredArgsConstructor
public class RecordController {
    private final RecordService recordService;

    @PostMapping
    public ResponseEntity<RecordResponse> createRecord(@Valid @RequestBody RecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recordService.createRecord(request));
    }

    @GetMapping("/{recordId}")
    public ResponseEntity<RecordResponse> getRecordById(@PathVariable Long recordId) {
        return ResponseEntity.ok(recordService.getRecordById(recordId));
    }

    @DeleteMapping("/{recordId}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long recordId) {
        recordService.deleteRecord(recordId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<RecordResponse>> getFilteredRecords(
            @RequestParam(name = "user_id", required = false) Long userId,
            @RequestParam(name = "category_id", required = false) Long categoryId) {
        return ResponseEntity.ok(recordService.getFilteredRecords(userId, categoryId));
    }
}