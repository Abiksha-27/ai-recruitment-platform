package com.recruitment.repository;

import com.recruitment.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    Optional<Candidate> findByEmail(String email);
    List<Candidate> findByLocationContaining(String location);
    
    @Query("SELECT c FROM Candidate c JOIN c.skills s WHERE s.skillName LIKE %:skill%")
    List<Candidate> findBySkill(@Param("skill") String skill);
    
    @Query("SELECT c FROM Candidate c WHERE c.matchScore >= :minScore")
    List<Candidate> findByMatchScoreGreaterThanEqual(@Param("minScore") Double minScore);
}