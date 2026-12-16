package com.codekitchen.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.codekitchen.entity.Record;
import com.codekitchen.entity.RecordStatus;

import java.util.List;
import java.util.Optional;
public interface RecordRepository extends JpaRepository<Record, Integer> {
    @Modifying
    @Query("""
        UPDATE Record r
        SET r.status = :status
        WHERE r.id = :id AND r.user.id = :userId
        """)
    int updateByIdAndUserId(
            @Param("id") int id,
            @Param("userId") int userId,
            @Param("status") RecordStatus status
    );
    @Modifying
    @Query("""
        DELETE FROM Record r
        WHERE r.id = :id AND r.user.id = :userId
        """)
    int deleteByIdAndUserId(
            @Param("id") int id,
            @Param("userId") int userId
    );
    List<Record> findAllByStatus(RecordStatus status);
    List<Record> findAllByStatusAndTitleContainsOrderByIdDesc(
            RecordStatus status, String titlePart);
    int countAllByStatus(RecordStatus status);
    Optional<Record> findFirstByTitleContains(String titlePart);
}
