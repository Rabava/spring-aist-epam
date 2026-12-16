package com.codekitchen.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.codekitchen.exception.ResourceNotFoundException;
import com.codekitchen.entity.Record;
import com.codekitchen.entity.RecordStatus;
import com.codekitchen.entity.User;
import com.codekitchen.entity.dto.RecordsContainerDto;
import com.codekitchen.repository.RecordRepository;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecordService {
    private final UserService userService;
    private final RecordRepository recordRepository;

    /**
     * Creates a record service with the required user and record services.
     *
     * @param userService the service used to access the current user
     * @param recordRepository the repository used to persist records
     */
    public RecordService(UserService userService, RecordRepository recordRepository) {
        this.userService = userService;
        this.recordRepository = recordRepository;
    }

    /**
     * Retrieves the current user's records, optionally filtering by record status.
     * A null, blank, or unrecognized filter leaves the records unfiltered.
     *
     * @param filterMode the status name to filter by, or null or blank for all records
     * @return the user's records and the total counts of done and active records
     */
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

        String filterModeInUpperCase = filterMode.toUpperCase(Locale.ROOT);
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

    /**
     * Creates a record for the current user when the title is not null or blank.
     *
     * @param title the title of the record to create
     */
    public void saveRecord(String title) {
        if (title != null && !title.isBlank()) {
            User user = userService.getCurrentUser();
            recordRepository.save(new Record(title, user));
        }
    }

    /**
     * Updates the status of a record belonging to the current user.
     *
     * @param id the ID of the record to update
     * @param newStatus the status to assign to the record
     * @throws ResourceNotFoundException if the record is not found or is not accessible
     */
    public void updateRecordStatus(int id, RecordStatus newStatus) {
        User currentUser = userService.getCurrentUser();
        int updatedRows = recordRepository.updateByIdAndUserId(
                id,
                currentUser.getId(),
                newStatus
        );
        if (updatedRows == 0) {
            throw new ResourceNotFoundException(
                    "Record not found or no longer accessible"
            );
        }
    }

    /**
     * Deletes a record belonging to the current user.
     *
     * @param id the ID of the record to delete
     * @throws ResourceNotFoundException if the record is not found or is not accessible
     */
    public void deleteRecord(int id) {
        User currentUser = userService.getCurrentUser();
        int deletedRows = recordRepository.deleteByIdAndUserId(
                id,
                currentUser.getId()
        );
        if (deletedRows == 0) {
            throw new ResourceNotFoundException(
                    "Record not found or no longer accessible"
            );
        }
    }
}