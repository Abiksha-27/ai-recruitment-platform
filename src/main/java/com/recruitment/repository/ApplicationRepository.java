package com.recruitment.repository;

import com.recruitment.model.Application;
import com.recruitment.model.ApplicationStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobPosting_Id(Long jobId);
    List<Application> findByCandidate_Id(Long candidateId);
    List<Application> findByStatus(ApplicationStatus status);
    List<Application> findByJobPosting_IdAndStatus(Long jobId, ApplicationStatus status);
}