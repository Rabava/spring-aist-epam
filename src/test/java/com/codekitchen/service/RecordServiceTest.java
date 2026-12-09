package com.codekitchen.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.codekitchen.controller.exception.ResourceNotFoundException;
import com.codekitchen.entity.Record;
import com.codekitchen.entity.RecordStatus;
import com.codekitchen.entity.User;
import com.codekitchen.entity.UserRole;
import com.codekitchen.entity.dto.RecordsContainerDto;
import com.codekitchen.repository.RecordRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecordServiceTest {

    private static final int USER_ID = 7;
    private static final String USER_NAME = "alice";

    @Mock
    private UserService userService;

    @Mock
    private RecordRepository recordRepository;

    @InjectMocks
    private RecordService recordService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User(USER_NAME, "alice@test.com", "hash", UserRole.USER);
        currentUser.setId(USER_ID);
        currentUser.setRecords(new ArrayList<>());
    }

    @Nested
    class SaveRecord {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "   ", "\t", "\n"})
        void should_notSaveAnything_when_titleIsNullOrBlank(String title) {
            recordService.saveRecord(title);

            then(recordRepository).should(never()).save(any());
            then(userService).should(never()).getCurrentUser();
        }

        @Test
        void should_saveActiveRecordOwnedByCurrentUser_when_titleIsValid() {
            given(userService.getCurrentUser()).willReturn(currentUser);

            recordService.saveRecord("Buy milk");

            ArgumentCaptor<Record> captor = ArgumentCaptor.forClass(Record.class);
            then(recordRepository).should().save(captor.capture());
            Record saved = captor.getValue();
            assertThat(saved.getTitle()).isEqualTo("Buy milk");
            assertThat(saved.getStatus()).isEqualTo(RecordStatus.ACTIVE);
            assertThat(saved.getUser()).isSameAs(currentUser);
        }
    }

    @Nested
    class FindAllRecords {

        @Test
        void should_returnEmptyContainer_when_userHasNoRecords() {
            given(userService.getCurrentUser()).willReturn(currentUser);

            RecordsContainerDto result = recordService.findAllRecords(null);

            assertThat(result.getUserName()).isEqualTo(USER_NAME);
            assertThat(result.getRecords()).isEmpty();
            assertThat(result.getNumberOfDoneRecords()).isZero();
            assertThat(result.getNumberOfActiveRecords()).isZero();
        }

        @Test
        void should_returnEmptyRecordsAndZeroCounts_when_filteringAndUserHasNoRecords() {
            given(userService.getCurrentUser()).willReturn(currentUser);

            RecordsContainerDto result = recordService.findAllRecords("active");

            assertThat(result.getRecords()).isEmpty();
            assertThat(result.getNumberOfDoneRecords()).isZero();
            assertThat(result.getNumberOfActiveRecords()).isZero();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  ", "unknown", "all"})
        void should_returnAllRecordsSortedById_when_filterIsMissingOrUnsupported(String filterMode) {
            givenRecords(
                    record(3, RecordStatus.DONE),
                    record(1, RecordStatus.ACTIVE),
                    record(2, RecordStatus.DONE));

            RecordsContainerDto result = recordService.findAllRecords(filterMode);

            assertThat(result.getRecords()).extracting(Record::getId).containsExactly(1, 2, 3);
            assertThat(result.getNumberOfDoneRecords()).isEqualTo(2);
            assertThat(result.getNumberOfActiveRecords()).isEqualTo(1);
        }

        @ParameterizedTest
        @ValueSource(strings = {"active", "ACTIVE", "Active"})
        void should_returnOnlyActiveRecords_when_filterIsActive(String filterMode) {
            givenRecords(
                    record(3, RecordStatus.DONE),
                    record(2, RecordStatus.ACTIVE),
                    record(1, RecordStatus.ACTIVE));

            RecordsContainerDto result = recordService.findAllRecords(filterMode);

            assertThat(result.getRecords())
                    .extracting(Record::getId, Record::getStatus)
                    .containsExactly(
                            tuple(1, RecordStatus.ACTIVE),
                            tuple(2, RecordStatus.ACTIVE));
        }

        @ParameterizedTest
        @ValueSource(strings = {"done", "DONE", "Done"})
        void should_returnOnlyDoneRecords_when_filterIsDone(String filterMode) {
            givenRecords(
                    record(1, RecordStatus.ACTIVE),
                    record(3, RecordStatus.DONE),
                    record(2, RecordStatus.DONE));

            RecordsContainerDto result = recordService.findAllRecords(filterMode);

            assertThat(result.getRecords()).extracting(Record::getId).containsExactly(2, 3);
            assertThat(result.getRecords()).allMatch(r -> r.getStatus() == RecordStatus.DONE);
        }

        @Test
        void should_keepCountsOfAllRecords_when_listIsFiltered() {
            givenRecords(
                    record(1, RecordStatus.ACTIVE),
                    record(2, RecordStatus.DONE),
                    record(3, RecordStatus.DONE));

            RecordsContainerDto result = recordService.findAllRecords("active");

            assertThat(result.getRecords()).hasSize(1);
            assertThat(result.getNumberOfDoneRecords()).isEqualTo(2);
            assertThat(result.getNumberOfActiveRecords()).isEqualTo(1);
        }

        @Test
        void should_returnEmptyList_when_noRecordMatchesFilter() {
            givenRecords(record(1, RecordStatus.ACTIVE), record(2, RecordStatus.ACTIVE));

            RecordsContainerDto result = recordService.findAllRecords("done");

            assertThat(result.getRecords()).isEmpty();
            assertThat(result.getNumberOfActiveRecords()).isEqualTo(2);
            assertThat(result.getNumberOfDoneRecords()).isZero();
        }

        private void givenRecords(Record... records) {
            currentUser.setRecords(new ArrayList<>(List.of(records)));
            given(userService.getCurrentUser()).willReturn(currentUser);
        }
    }

    @Nested
    class UpdateRecordStatus {

        @ParameterizedTest
        @EnumSource(RecordStatus.class)
        void should_updateOwnRecord_when_repositoryUpdatesOneRow(RecordStatus newStatus) {
            given(userService.getCurrentUser()).willReturn(currentUser);
            given(recordRepository.updateByIdAndUserId(10, USER_ID, newStatus)).willReturn(1);

            recordService.updateRecordStatus(10, newStatus);

            then(recordRepository).should().updateByIdAndUserId(10, USER_ID, newStatus);
        }

        @Test
        void should_throwNotFound_when_recordIsMissingOrBelongsToAnotherUser() {
            given(userService.getCurrentUser()).willReturn(currentUser);
            given(recordRepository.updateByIdAndUserId(10, USER_ID, RecordStatus.DONE)).willReturn(0);

            assertThatThrownBy(() -> recordService.updateRecordStatus(10, RecordStatus.DONE))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Record not found or no longer accessible");
        }

        @Test
        void should_scopeUpdateToCurrentUserId_when_updating() {
            given(userService.getCurrentUser()).willReturn(currentUser);
            given(recordRepository.updateByIdAndUserId(anyInt(), anyInt(), any())).willReturn(0);

            assertThatThrownBy(() -> recordService.updateRecordStatus(99, RecordStatus.DONE))
                    .isInstanceOf(ResourceNotFoundException.class);

            then(recordRepository).should().updateByIdAndUserId(99, USER_ID, RecordStatus.DONE);
        }
    }

    @Nested
    class DeleteRecord {

        @Test
        void should_deleteOwnRecord_when_repositoryDeletesOneRow() {
            given(userService.getCurrentUser()).willReturn(currentUser);
            given(recordRepository.deleteByIdAndUserId(10, USER_ID)).willReturn(1);

            recordService.deleteRecord(10);

            then(recordRepository).should().deleteByIdAndUserId(10, USER_ID);
        }

        @Test
        void should_throwNotFound_when_recordIsMissingOrBelongsToAnotherUser() {
            given(userService.getCurrentUser()).willReturn(currentUser);
            given(recordRepository.deleteByIdAndUserId(10, USER_ID)).willReturn(0);

            assertThatThrownBy(() -> recordService.deleteRecord(10))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Record not found or no longer accessible");
        }

        @Test
        void should_scopeDeleteToCurrentUserId_when_deleting() {
            given(userService.getCurrentUser()).willReturn(currentUser);
            given(recordRepository.deleteByIdAndUserId(anyInt(), anyInt())).willReturn(0);

            assertThatThrownBy(() -> recordService.deleteRecord(99))
                    .isInstanceOf(ResourceNotFoundException.class);

            then(recordRepository).should().deleteByIdAndUserId(99, USER_ID);
            then(recordRepository).should(never()).deleteById(anyInt());
        }
    }

    private static Record record(int id, RecordStatus status) {
        Record record = new Record("title" + id, status);
        record.setId(id);
        return record;
    }
}
