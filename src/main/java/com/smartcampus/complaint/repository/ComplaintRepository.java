package com.smartcampus.complaint.repository;

import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Complaint;
import com.smartcampus.complaint.model.Priority;
import com.smartcampus.complaint.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @Query("select c from Complaint c join fetch c.student where c.student.id = :studentId order by c.createdAt desc, c.id desc")
    List<Complaint> findByStudentId(@Param("studentId") Long studentId);

    /** Admin listing; a null filter means "any". */
    @Query("select c from Complaint c join fetch c.student "
            + "where (:category is null or c.category = :category) "
            + "and (:status is null or c.status = :status) "
            + "and (lower(c.title) like :pattern escape '!' "
            + "  or lower(c.description) like :pattern escape '!' "
            + "  or lower(c.location) like :pattern escape '!' "
            + "  or lower(c.student.name) like :pattern escape '!' "
            + "  or lower(c.student.rollNumber) like :pattern escape '!') "
            + "order by c.createdAt desc, c.id desc")
    List<Complaint> search(@Param("category") Category category, @Param("status") Status status,
                           @Param("pattern") String pattern);

    /** Loads the student together with the complaint (open-in-view is off, so no lazy loading later). */
    @Query("select c from Complaint c join fetch c.student where c.id = :id")
    Optional<Complaint> findWithStudentById(@Param("id") Long id);

    long countByStatus(Status status);

    long countByCategory(Category category);

    long countByPriority(Priority priority);
}
