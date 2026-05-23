package com.evihash.repository;

import com.evihash.entity.CaseHandler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface CaseHandlerRepository extends JpaRepository<CaseHandler, Long> {
    Optional<CaseHandler> findByUsername(String username);
    Optional<CaseHandler> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<CaseHandler> findByCreatedByAdminId(Long adminId);
}
