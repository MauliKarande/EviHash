package com.evihash.repository;

import com.evihash.entity.FIR;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FIRRepository extends JpaRepository<FIR, Long> {
    Optional<FIR> findByFirNumber(String firNumber);
    boolean existsByFirNumber(String firNumber);
    List<FIR> findByCreatedById(Long handlerId);
    List<FIR> findByCaseStatus(FIR.CaseStatus status);
    List<FIR> findByPoliceStationContainingIgnoreCase(String policeStation);
    
    @Query("SELECT f FROM FIR f ORDER BY f.createdAt DESC")
    List<FIR> findAllOrderByCreatedAtDesc();
    
    @Query("SELECT COUNT(f) FROM FIR f WHERE f.caseStatus = :status")
    long countByStatus(FIR.CaseStatus status);
}
