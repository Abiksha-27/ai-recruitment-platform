package com.recruitment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Application {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;
    
    @ManyToOne
    @JoinColumn(name = "job_posting_id", nullable = false)
    private JobPosting jobPosting;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ApplicationStatus status;
    
    @Column(name = "match_score")
    private Double matchScore;
    
    @Column(name = "ai_analysis", columnDefinition = "TEXT")
    private String aiAnalysis;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "applied_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date appliedAt;
    
    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
    
    @PrePersist
    protected void onCreate() {
        appliedAt = new Date();
        updatedAt = new Date();
        if (status == null) {
            status = ApplicationStatus.APPLIED;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Date();
    }
    public static enum ApplicationStatus {
        APPLIED,
        SCREENING,
        INTERVIEW,
        OFFER,
        HIRED,
        REJECTED
    }
}
