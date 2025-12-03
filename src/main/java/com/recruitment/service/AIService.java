package com.recruitment.service;

import com.recruitment.model.Candidate;
import com.recruitment.model.JobPosting;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AIService {
    
    public Map<String, Object> analyzeResume(String resumeText) {
        // Extract skills from resume text
        List<String> extractedSkills = extractSkillsFromResume(resumeText);
        
        // Generate AI summary
        String aiSummary = generateAISummary(resumeText);
        
        // Extract candidate information
        Map<String, Object> candidateInfo = extractCandidateInfo(resumeText);
        
        // Calculate initial match score
        double matchScore = calculateInitialMatchScore(extractedSkills);
        
        return Map.of(
            "extractedSkills", extractedSkills,
            "aiSummary", aiSummary,
            "candidateInfo", candidateInfo,
            "matchScore", matchScore,
            "analysisDate", new Date()
        );
    }
    
    private List<String> extractSkillsFromResume(String resumeText) {
        // Common tech skills to look for
        String[] commonSkills = {
            "Java", "Spring Boot", "Spring Framework", "Hibernate", "JPA",
            "Python", "Django", "Flask", "JavaScript", "TypeScript",
            "React", "Angular", "Vue.js", "Node.js", "Express.js",
            "SQL", "MySQL", "PostgreSQL", "MongoDB", "Redis",
            "AWS", "Azure", "Google Cloud", "Docker", "Kubernetes",
            "Git", "REST API", "Microservices", "CI/CD", "Jenkins",
            "Agile", "Scrum", "DevOps", "Linux", "Windows"
        };
        
        List<String> foundSkills = new ArrayList<>();
        String textLower = resumeText.toLowerCase();
        
        for (String skill : commonSkills) {
            if (textLower.contains(skill.toLowerCase())) {
                foundSkills.add(skill);
            }
        }
        
        // If no skills found, add some default ones
        if (foundSkills.isEmpty()) {
            foundSkills.addAll(Arrays.asList("Java", "Spring Boot", "SQL"));
        }
        
        return foundSkills;
    }
    
    private String generateAISummary(String resumeText) {
        // Mock AI summary generation
        if (resumeText.toLowerCase().contains("senior") || resumeText.toLowerCase().contains("lead")) {
            return "Experienced professional with leadership capabilities. " +
                   "Strong technical background and excellent problem-solving skills. " +
                   "Proven track record of delivering complex projects.";
        } else if (resumeText.toLowerCase().contains("junior") || resumeText.toLowerCase().contains("entry")) {
            return "Eager and motivated entry-level professional. " +
                   "Quick learner with strong foundational knowledge. " +
                   "Excellent team player with good communication skills.";
        } else {
            return "Skilled professional with solid technical expertise. " +
                   "Strong analytical and problem-solving abilities. " +
                   "Team-oriented with excellent collaboration skills.";
        }
    }
    
    private Map<String, Object> extractCandidateInfo(String resumeText) {
        Map<String, Object> info = new HashMap<>();
        
        // Mock extraction - in real app, use NLP
        info.put("fullName", "John Doe");
        info.put("email", "john.doe@example.com");
        info.put("phone", "+1 (555) 123-4567");
        info.put("location", "San Francisco, CA");
        info.put("yearsOfExperience", 5);
        info.put("education", "Bachelor's in Computer Science");
        info.put("currentRole", "Software Engineer");
        
        return info;
    }
    
    private double calculateInitialMatchScore(List<String> skills) {
        if (skills.isEmpty()) return 50.0;
        
        // Higher score for more skills
        double baseScore = Math.min(skills.size() * 5, 70);
        
        // Add some randomness
        double randomFactor = 10 + (Math.random() * 20);
        
        return Math.min(baseScore + randomFactor, 95.0);
    }
    
    public double calculateJobMatchScore(Candidate candidate, JobPosting job) {
        List<com.recruitment.model.CandidateSkill> candidateSkills = candidate.getSkills();
        List<com.recruitment.model.JobSkill> jobSkills = job.getRequiredSkills();
        
        if (candidateSkills.isEmpty() || jobSkills.isEmpty()) {
            return 0.0;
        }
        
        double totalScore = 0.0;
        double maxPossibleScore = 0.0;
        
        for (com.recruitment.model.JobSkill jobSkill : jobSkills) {
            int importance = jobSkill.getImportance() != null ? jobSkill.getImportance() : 5;
            maxPossibleScore += importance;
            
            for (com.recruitment.model.CandidateSkill candidateSkill : candidateSkills) {
                if (candidateSkill.getSkillName().equalsIgnoreCase(jobSkill.getSkillName())) {
                    double skillMatch = calculateSkillMatch(candidateSkill, jobSkill);
                    totalScore += skillMatch * importance;
                    break;
                }
            }
        }
        
        return maxPossibleScore > 0 ? (totalScore / maxPossibleScore) * 100 : 0;
    }
    
    private double calculateSkillMatch(
            com.recruitment.model.CandidateSkill candidateSkill,
            com.recruitment.model.JobSkill jobSkill) {
        
        Map<String, Integer> levelValues = Map.of(
            "BEGINNER", 1,
            "INTERMEDIATE", 2,
            "ADVANCED", 3,
            "EXPERT", 4
        );
        
        int candidateLevel = levelValues.getOrDefault(
            candidateSkill.getLevel().toUpperCase(), 0);
        int requiredLevel = levelValues.getOrDefault(
            jobSkill.getRequiredLevel().toUpperCase(), 0);
        
        if (candidateLevel >= requiredLevel) {
            return 1.0;
        } else {
            return (double) candidateLevel / requiredLevel;
        }
    }
    
    public Map<String, Object> analyzeSkillGap(Candidate candidate, JobPosting job) {
        List<Map<String, Object>> skillGaps = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        
        for (com.recruitment.model.JobSkill jobSkill : job.getRequiredSkills()) {
            boolean found = false;
            
            for (com.recruitment.model.CandidateSkill candidateSkill : candidate.getSkills()) {
                if (candidateSkill.getSkillName().equalsIgnoreCase(jobSkill.getSkillName())) {
                    found = true;
                    
                    Map<String, Integer> levelValues = Map.of(
                        "BEGINNER", 1, "INTERMEDIATE", 2, "ADVANCED", 3, "EXPERT", 4
                    );
                    
                    int candidateLevel = levelValues.getOrDefault(
                        candidateSkill.getLevel().toUpperCase(), 0);
                    int requiredLevel = levelValues.getOrDefault(
                        jobSkill.getRequiredLevel().toUpperCase(), 0);
                    
                    if (candidateLevel < requiredLevel) {
                        Map<String, Object> gap = new HashMap<>();
                        gap.put("skill", jobSkill.getSkillName());
                        gap.put("currentLevel", candidateSkill.getLevel());
                        gap.put("requiredLevel", jobSkill.getRequiredLevel());
                        gap.put("gap", requiredLevel - candidateLevel);
                        skillGaps.add(gap);
                        
                        // Add learning recommendation
                        recommendations.add(getLearningRecommendation(
                            jobSkill.getSkillName(), 
                            candidateSkill.getLevel(), 
                            jobSkill.getRequiredLevel()
                        ));
                    }
                    break;
                }
            }
            
            if (!found) {
                Map<String, Object> gap = new HashMap<>();
                gap.put("skill", jobSkill.getSkillName());
                gap.put("currentLevel", "NOT FOUND");
                gap.put("requiredLevel", jobSkill.getRequiredLevel());
                gap.put("gap", "MISSING_SKILL");
                skillGaps.add(gap);
                
                recommendations.add(getLearningRecommendation(
                    jobSkill.getSkillName(), 
                    "BEGINNER", 
                    jobSkill.getRequiredLevel()
                ));
            }
        }
        
        return Map.of(
            "skillGaps", skillGaps,
            "recommendations", recommendations,
            "totalGaps", skillGaps.size(),
            "candidateName", candidate.getFirstName() + " " + candidate.getLastName(),
            "jobTitle", job.getTitle()
        );
    }
    
    private String getLearningRecommendation(String skill, String currentLevel, String requiredLevel) {
        Map<String, String> coursePlatforms = Map.of(
            "Java", "Oracle University",
            "Spring Boot", "Spring Academy",
            "Python", "Coursera",
            "React", "Udemy",
            "AWS", "AWS Training",
            "Docker", "Docker Academy"
        );
        
        String platform = coursePlatforms.getOrDefault(skill, "Coursera/Udemy");
        
        return String.format(
            "For %s: Progress from %s to %s level. Recommended platform: %s",
            skill, currentLevel, requiredLevel, platform
        );
    }
}