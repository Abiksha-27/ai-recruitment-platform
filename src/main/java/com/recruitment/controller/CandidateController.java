package com.recruitment.controller;

import com.recruitment.model.Candidate;
import com.recruitment.model.JobPosting;
import com.recruitment.service.AIService;
import com.recruitment.service.CandidateService;
import com.recruitment.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CandidateController {
    
    private final CandidateService candidateService;
    private final JobService jobService;
    private final AIService aiService;
    
    @PostMapping("/process-resume")
    public ResponseEntity<?> processResume(@RequestBody Map<String, String> request) {
        try {
            String resumeText = request.get("resumeText");
            if (resumeText == null || resumeText.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Resume text is required"));
            }
            
            Map<String, Object> analysis = aiService.analyzeResume(resumeText);
            return ResponseEntity.ok(analysis);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createCandidate(@RequestBody Candidate candidate) {
        try {
            Candidate savedCandidate = candidateService.createCandidate(candidate);
            return ResponseEntity.ok(savedCandidate);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        return ResponseEntity.ok(candidateService.getAllCandidates());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getCandidate(@PathVariable Long id) {
        try {
            Candidate candidate = candidateService.getCandidateById(id);
            return ResponseEntity.ok(candidate);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCandidate(@PathVariable Long id,
                                           @RequestBody Candidate candidateDetails) {
        try {
            Candidate updatedCandidate = candidateService.updateCandidate(id, candidateDetails);
            return ResponseEntity.ok(updatedCandidate);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCandidate(@PathVariable Long id) {
        try {
            candidateService.deleteCandidate(id);
            return ResponseEntity.ok(Map.of("message", "Candidate deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{candidateId}/analyze-skill-gap/{jobId}")
    public ResponseEntity<?> analyzeSkillGap(@PathVariable Long candidateId,
                                           @PathVariable Long jobId) {
        try {
            Candidate candidate = candidateService.getCandidateById(candidateId);
            JobPosting job = jobService.getJobById(jobId);
            
            Map<String, Object> analysis = aiService.analyzeSkillGap(candidate, job);
            
            // Also calculate match score
            double matchScore = aiService.calculateJobMatchScore(candidate, job);
            analysis.put("matchScore", matchScore);
            
            return ResponseEntity.ok(analysis);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{candidateId}/calculate-match/{jobId}")
    public ResponseEntity<?> calculateMatch(@PathVariable Long candidateId,
                                          @PathVariable Long jobId) {
        try {
            Candidate candidate = candidateService.getCandidateById(candidateId);
            JobPosting job = jobService.getJobById(jobId);
            
            double matchScore = aiService.calculateJobMatchScore(candidate, job);
            
            Map<String, Object> response = new HashMap<>();
            response.put("candidateId", candidateId);
            response.put("jobId", jobId);
            response.put("matchScore", matchScore);
            response.put("candidateName", candidate.getFirstName() + " " + candidate.getLastName());
            response.put("jobTitle", job.getTitle());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/search/skill/{skill}")
    public ResponseEntity<?> searchBySkill(@PathVariable String skill) {
        try {
            List<Candidate> candidates = candidateService.searchCandidatesBySkill(skill);
            return ResponseEntity.ok(candidates);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/search/location/{location}")
    public ResponseEntity<?> searchByLocation(@PathVariable String location) {
        try {
            List<Candidate> candidates = candidateService.searchCandidatesByLocation(location);
            return ResponseEntity.ok(candidates);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        return ResponseEntity.ok(Map.of("message", "Candidates API is working!"));
    }
}