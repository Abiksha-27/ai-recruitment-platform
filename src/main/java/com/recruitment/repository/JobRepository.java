package com.recruitment.repository;

import com.recruitment.model.JobPosting;
import com.recruitment.model.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<JobPosting, Long> {
    List<JobPosting> findByStatus(JobStatus status);
    List<JobPosting> findByDepartment(String department);
    List<JobPosting> findByCreatedBy_Id(Long userId);
}