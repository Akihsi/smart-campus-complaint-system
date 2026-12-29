package com.smartcampus.complaint.repository;

import com.smartcampus.complaint.model.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    @Query("select h from StatusHistory h where h.complaint.id = :complaintId order by h.changedAt asc, h.id asc")
    List<StatusHistory> findTimeline(@Param("complaintId") Long complaintId);
}
