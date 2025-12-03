package com.recruitment.service;

import com.recruitment.model.Candidate;
import com.recruitment.repository.CandidateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidateService {
    
    private final CandidateRepository candidateRepository;
    
    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }
    
    public Candidate getCandidateById(Long id) {
        return candidateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));
    }
    
    public Candidate createCandidate(Candidate candidate) {
        if (candidateRepository.findByEmail(candidate.getEmail()).isPresent()) {
            throw new RuntimeException("Candidate with this email already exists");
        }
        return candidateRepository.save(candidate);
    }
    
    public Candidate updateCandidate(Long id, Candidate candidateDetails) {
        Candidate candidate = getCandidateById(id);
        
        candidate.setFirstName(candidateDetails.getFirstName());
        candidate.setLastName(candidateDetails.getLastName());
        candidate.setPhone(candidateDetails.getPhone());
        candidate.setLocation(candidateDetails.getLocation());
        candidate.setSummary(candidateDetails.getSummary());
        candidate.setResumeText(candidateDetails.getResumeText());
        candidate.setResumeUrl(candidateDetails.getResumeUrl());
        candidate.setMatchScore(candidateDetails.getMatchScore());
        
        if (candidateDetails.getSkills() != null) {
            candidate.setSkills(candidateDetails.getSkills());
        }
        
        return candidateRepository.save(candidate);
    }
    
    public void deleteCandidate(Long id) {
        if (!candidateRepository.existsById(id)) {
            throw new RuntimeException("Candidate not found with id: " + id);
        }
        candidateRepository.deleteById(id);
    }
    
    public List<Candidate> searchCandidatesBySkill(String skill) {
        return candidateRepository.findBySkill(skill);
    }
    
    public List<Candidate> searchCandidatesByLocation(String location) {
        return candidateRepository.findByLocationContaining(location);
    }
    
    public List<Candidate> getCandidatesWithMinScore(Double minScore) {
        return candidateRepository.findByMatchScoreGreaterThanEqual(minScore);
    }
}