package com.evihash.repository;

import com.evihash.entity.VerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {
    List<VerificationLog> findByEvidenceId(Long evidenceId);
    List<VerificationLog> findByVerifiedById(Long handlerId);
    
    @Query("SELECT v FROM VerificationLog v ORDER BY v.verifiedAt DESC")
    List<VerificationLog> findAllOrderByVerifiedAtDesc();
    
    @Query("SELECT COUNT(v) FROM VerificationLog v WHERE v.status = 'Authentic'")
    long countAuthentic();
    
    @Query("SELECT COUNT(v) FROM VerificationLog v WHERE v.status = 'Tampered'")
    long countTampered();
}
