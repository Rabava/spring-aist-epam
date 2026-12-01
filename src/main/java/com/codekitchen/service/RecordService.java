package com.codekitchen.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.codekitchen.controller.exception.ResourceNotFoundException;
import com.codekitchen.entity.Record;
import com.codekitchen.entity.RecordStatus;
import com.codekitchen.entity.User;
import com.codekitchen.entity.dto.RecordsContainerDto;
import com.codekitchen.repository.RecordRepository;

import com.codekitchen.controller.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecordService {
    private final UserService userService;
    private final RecordRepository recordRepository;

    public RecordService(UserService userService, RecordRepository recordRepository) {
        this.userService = userService;
        this.recordRepository = recordRepository;
    }

    @Transactional(readOnly = true)
    public RecordsContainerDto findAllRecords(String filterMode) {
        User user = userService.getCurrentUser();      
        List<Record> records = user.getRecords().stream()
                .sorted(Comparator.comparingInt(record -> record.getId()))
                .collect(Collectors.toList());
        int numberOfDoneRecords = (int) records.stream().filter(record -> record.getStatus() == RecordStatus.DONE).count();
        int numberOfActiveRecords = (int) records.stream().filter(record -> record.getStatus() == RecordStatus.ACTIVE).count();

        if (filterMode == null || filterMode.isBlank()) {
            return new RecordsContainerDto(user.getName(), records, numberOfDoneRecords, numberOfActiveRecords);
        }

        String filterModeInUpperCase = filterMode.toUpperCase();
        List<String> allowedFilterModes = Arrays.stream(RecordStatus.values())
            .map(status -> status.name())
                .collect(Collectors.toList());
        if (allowedFilterModes.contains(filterModeInUpperCase)) {
            List<Record> filteredRecords = records.stream()
                    .filter(record -> record.getStatus() == RecordStatus.valueOf(filterModeInUpperCase))
                    .collect(Collectors.toList());
            return new RecordsContainerDto(user.getName(), filteredRecords, numberOfDoneRecords, numberOfActiveRecords);
        } else {
            return new RecordsContainerDto(user.getName(), records, numberOfDoneRecords, numberOfActiveRecords);
        }
    }

    public void saveRecord(String title) {
        if (title != null && !title.isBlank()) {
            User user = userService.getCurrentUser();
            recordRepository.save(new Record(title, user));
        }
    }

    public void updateRecordStatus(int id, RecordStatus newStatus) {
        User currentUser = userService.getCurrentUser();
        Record existingRecord = recordRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Record not found"));

        if (existingRecord.getUser().getId() != currentUser.getId()) {
            throw new AccessDeniedException(
                    "Access denied: you don't own this record");
        }
        recordRepository.update(id, newStatus);
    }

    public void deleteRecord(int id) {
        User currentUser = userService.getCurrentUser();
        Record existingRecord = recordRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Record not found"));
        if (existingRecord.getUser().getId() != currentUser.getId()) {
            throw new AccessDeniedException(
                    "Access denied: you don't own this record");
        }
        recordRepository.deleteById(id);
    }
}