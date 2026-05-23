package com.evihash.service;

import com.evihash.entity.*;
import com.evihash.repository.*;
import com.evihash.util.FileStorageUtil;
import com.evihash.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EvidenceService {
    
    @Autowired
    private EvidenceRepository evidenceRepository;
    
    @Autowired
    private VerificationLogRepository verificationLogRepository;
    
    @Autowired
    private FIRRepository firRepository;
    
    @Autowired
    private CaseHandlerRepository caseHandlerRepository;
    
    @Autowired
    private HashUtil hashUtil;
    
    @Autowired
    private FileStorageUtil fileStorageUtil;
    
    public Evidence uploadEvidence(MultipartFile file, Long firId, Long handlerId) throws Exception {
        // Get FIR
        FIR fir = firRepository.findById(firId)
            .orElseThrow(() -> new Exception("FIR not found"));
        
        // Get handler
        CaseHandler handler = caseHandlerRepository.findById(handlerId)
            .orElseThrow(() -> new Exception("Case Handler not found"));
        
        // Store file
        String filePath = fileStorageUtil.storeFile(file, firId);
        
        // Generate hash
        String hash = hashUtil.generateHash(file);
        
        // Create evidence
        Evidence evidence = Evidence.builder()
            .fileName(file.getOriginalFilename())
            .fileType(fileStorageUtil.getFileType(file.getOriginalFilename()))
            .filePath(filePath)
            .address(filePath)          // PPT: ev_address = storage address
            .fileSize(file.getSize())
            .sha256Hash(hash)
            .verificationCount(0)
            .fir(fir)
            .uploadedBy(handler)
            .build();
        
        return evidenceRepository.save(evidence);
    }
    
    public VerificationLog verifyEvidence(MultipartFile file, Long evidenceId, Long handlerId) throws Exception {
        // Get evidence
        Evidence evidence = evidenceRepository.findById(evidenceId)
            .orElseThrow(() -> new Exception("Evidence not found"));
        
        // Get handler
        CaseHandler handler = caseHandlerRepository.findById(handlerId)
            .orElseThrow(() -> new Exception("Case Handler not found"));
        
        // Generate hash of uploaded file
        String newHash = hashUtil.generateHash(file);
        
        // Compare hashes
        String originalHash = evidence.getSha256Hash();
        boolean isAuthentic = hashUtil.isAuthentic(originalHash, newHash);
        double matchPercentage = hashUtil.compareHashes(originalHash, newHash);
        
        // Create verification log
        VerificationLog log = VerificationLog.builder()
            .originalHash(originalHash)
            .regeneratedHash(newHash)
            .matchPercentage(BigDecimal.valueOf(matchPercentage))
            .status(isAuthentic ? VerificationLog.VerificationStatus.Authentic : VerificationLog.VerificationStatus.Tampered)
            .verificationDate(java.time.LocalDate.now())   // PPT: vlog_date_of_birth
            .evidence(evidence)
            .verifiedBy(handler)
            .build();
        
        // Increment verification count
        evidence.incrementVerificationCount();
        evidenceRepository.save(evidence);
        
        return verificationLogRepository.save(log);
    }
    
    public Optional<Evidence> findById(Long id) {
        return evidenceRepository.findById(id);
    }
    
    public List<Evidence> findAll() {
        return evidenceRepository.findAllOrderByUploadedAtDesc();
    }
    
    public List<Evidence> findByFirId(Long firId) {
        return evidenceRepository.findByFirId(firId);
    }
    
    public List<Evidence> findByHandlerId(Long handlerId) {
        return evidenceRepository.findByUploadedById(handlerId);
    }
    
    public List<VerificationLog> getVerificationLogs(Long evidenceId) {
        return verificationLogRepository.findByEvidenceId(evidenceId);
    }
    
    public List<VerificationLog> getAllVerificationLogs() {
        return verificationLogRepository.findAllOrderByVerifiedAtDesc();
    }
    
    public long count() {
        return evidenceRepository.count();
    }
    
    public long getTotalVerificationCount() {
        Long count = evidenceRepository.getTotalVerificationCount();
        return count != null ? count : 0;
    }
    
    public long countAuthentic() {
        return verificationLogRepository.countAuthentic();
    }
    
    public long countTampered() {
        return verificationLogRepository.countTampered();
    }
}
