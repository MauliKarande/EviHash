package com.evihash.repository;

import com.evihash.entity.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvidenceRepository extends JpaRepository<Evidence, Long> {
    List<Evidence> findByFirId(Long firId);
    List<Evidence> findByUploadedById(Long handlerId);
    
    @Query("SELECT e FROM Evidence e ORDER BY e.uploadedAt DESC")
    List<Evidence> findAllOrderByUploadedAtDesc();
    
    @Query("SELECT SUM(e.verificationCount) FROM Evidence e")
    Long getTotalVerificationCount();
}
