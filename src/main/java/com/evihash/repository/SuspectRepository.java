package com.evihash.repository;

import com.evihash.entity.Suspect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SuspectRepository extends JpaRepository<Suspect, Long> {
    List<Suspect> findByFirId(Long firId);
}
