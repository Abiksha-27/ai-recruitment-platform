package com.recruitment.controller;

import com.recruitment.model.JobPosting;
import com.recruitment.model.User;
import com.recruitment.security.JwtService;
import com.recruitment.service.JobService;
import com.recruitment.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class JobController {
    
    private final JobService jobService;
    private final UserService userService;
    private final JwtService jwtService;
    
    @GetMapping
    public ResponseEntity<List<JobPosting>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getJob(@PathVariable Long id) {
        try {
            JobPosting job = jobService.getJobById(id);
            return ResponseEntity.ok(job);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping
    @PreAuthorize("hasRole('HR_MANAGER') or hasRole('RECRUITER')")
    public ResponseEntity<?> createJob(
            @RequestBody JobPosting job,
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Extract user from JWT token
            String token = authHeader.substring(7);
            String email = jwtService.extractUsername(token);
            User createdBy = userService.getUserByEmail(email);
            
            JobPosting savedJob = jobService.createJob(job, createdBy);
            return ResponseEntity.ok(savedJob);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HR_MANAGER') or hasRole('RECRUITER')")
    public ResponseEntity<?> updateJob(
            @PathVariable Long id,
            @RequestBody JobPosting jobDetails) {
        try {
            JobPosting updatedJob = jobService.updateJob(id, jobDetails);
            return ResponseEntity.ok(updatedJob);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('HR_MANAGER')")
    public ResponseEntity<?> deleteJob(@PathVariable Long id) {
        try {
            jobService.deleteJob(id);
            return ResponseEntity.ok(Map.of("message", "Job deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getJobsByStatus(@PathVariable String status) {
        try {
            com.recruitment.model.JobStatus jobStatus = 
                com.recruitment.model.JobStatus.valueOf(status.toUpperCase());
            List<JobPosting> jobs = jobService.getJobsByStatus(jobStatus);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status or " + e.getMessage()));
        }
    }
    
    @GetMapping("/department/{department}")
    public ResponseEntity<?> getJobsByDepartment(@PathVariable String department) {
        try {
            List<JobPosting> jobs = jobService.getJobsByDepartment(department);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getJobsByUser(@PathVariable Long userId) {
        try {
            List<JobPosting> jobs = jobService.getJobsByUser(userId);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<?> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String department) {
        try {
            List<JobPosting> allJobs = jobService.getAllJobs();
            List<JobPosting> filteredJobs = allJobs.stream()
                .filter(job -> {
                    boolean matches = true;
                    if (keyword != null && !keyword.trim().isEmpty()) {
                        matches = job.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                                 (job.getDescription() != null && 
                                  job.getDescription().toLowerCase().contains(keyword.toLowerCase()));
                    }
                    if (matches && location != null && !location.trim().isEmpty()) {
                        matches = job.getLocation().toLowerCase().contains(location.toLowerCase());
                    }
                    if (matches && department != null && !department.trim().isEmpty()) {
                        matches = job.getDepartment().toLowerCase().contains(department.toLowerCase());
                    }
                    return matches;
                })
                .toList();
            return ResponseEntity.ok(filteredJobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{jobId}/close")
    @PreAuthorize("hasRole('HR_MANAGER') or hasRole('RECRUITER')")
    public ResponseEntity<?> closeJob(@PathVariable Long jobId) {
        try {
            JobPosting job = jobService.getJobById(jobId);
            job.setStatus(com.recruitment.model.JobStatus.CLOSED);
            job.setClosedAt(new java.util.Date());
            JobPosting updatedJob = jobService.updateJob(jobId, job);
            return ResponseEntity.ok(updatedJob);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{jobId}/reopen")
    @PreAuthorize("hasRole('HR_MANAGER') or hasRole('RECRUITER')")
    public ResponseEntity<?> reopenJob(@PathVariable Long jobId) {
        try {
            JobPosting job = jobService.getJobById(jobId);
            job.setStatus(com.recruitment.model.JobStatus.OPEN);
            job.setClosedAt(null);
            JobPosting updatedJob = jobService.updateJob(jobId, job);
            return ResponseEntity.ok(updatedJob);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        return ResponseEntity.ok(Map.of("message", "Jobs API is working!"));
    }
}