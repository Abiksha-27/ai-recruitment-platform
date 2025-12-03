package com.recruitment.service;

import com.recruitment.model.JobPosting;
import com.recruitment.model.JobStatus;
import com.recruitment.model.User;
import com.recruitment.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {
    
    private final JobRepository jobRepository;
    
    public List<JobPosting> getAllJobs() {
        return jobRepository.findAll();
    }
    
    public JobPosting getJobById(Long id) {
        return jobRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
    }
    
    public JobPosting createJob(JobPosting job, User createdBy) {
        job.setCreatedBy(createdBy);
        job.setStatus(JobStatus.OPEN); // Default status
        return jobRepository.save(job);
    }
    
    public JobPosting updateJob(Long id, JobPosting jobDetails) {
        JobPosting job = getJobById(id);
        
        job.setTitle(jobDetails.getTitle());
        job.setDescription(jobDetails.getDescription());
        job.setDepartment(jobDetails.getDepartment());
        job.setLocation(jobDetails.getLocation());
        job.setEmploymentType(jobDetails.getEmploymentType());
        job.setMinSalary(jobDetails.getMinSalary());
        job.setMaxSalary(jobDetails.getMaxSalary());
        job.setStatus(jobDetails.getStatus());
        job.setClosedAt(jobDetails.getClosedAt());
        
        // Update required skills if provided
        if (jobDetails.getRequiredSkills() != null && !jobDetails.getRequiredSkills().isEmpty()) {
            job.getRequiredSkills().clear();
            job.getRequiredSkills().addAll(jobDetails.getRequiredSkills());
            // Set the job posting reference for each skill
            job.getRequiredSkills().forEach(skill -> skill.setJobPosting(job));
        }
        
        return jobRepository.save(job);
    }
    
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new RuntimeException("Job not found with id: " + id);
        }
        jobRepository.deleteById(id);
    }
    
    public List<JobPosting> getJobsByStatus(JobStatus status) {
        return jobRepository.findByStatus(status);
    }
    
    public List<JobPosting> getJobsByDepartment(String department) {
        return jobRepository.findByDepartment(department);
    }
    
    public List<JobPosting> getJobsByUser(Long userId) {
        return jobRepository.findByCreatedBy_Id(userId);
    }
}