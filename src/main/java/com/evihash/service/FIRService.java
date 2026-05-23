package com.evihash.service;

import com.evihash.entity.*;
import com.evihash.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FIRService {
    
    @Autowired
    private FIRRepository firRepository;
    
    @Autowired
    private SuspectRepository suspectRepository;
    
    @Autowired
    private VictimRepository victimRepository;
    
    public FIR save(FIR fir) throws Exception {
        // Check if FIR number exists
        if (firRepository.existsByFirNumber(fir.getFirNumber())) {
            throw new Exception("FIR number already exists");
        }
        return firRepository.save(fir);
    }
    
    public Optional<FIR> findById(Long id) {
        return firRepository.findById(id);
    }
    
    public Optional<FIR> findByFirNumber(String firNumber) {
        return firRepository.findByFirNumber(firNumber);
    }
    
    public List<FIR> findAll() {
        return firRepository.findAllOrderByCreatedAtDesc();
    }
    
    public List<FIR> findByHandlerId(Long handlerId) {
        return firRepository.findByCreatedById(handlerId);
    }
    
    public List<FIR> findByStatus(FIR.CaseStatus status) {
        return firRepository.findByCaseStatus(status);
    }
    
    public FIR update(FIR fir) throws Exception {
        FIR existing = firRepository.findById(fir.getId())
            .orElseThrow(() -> new Exception("FIR not found"));
        
        // Check FIR number uniqueness
        if (!existing.getFirNumber().equals(fir.getFirNumber()) && 
            firRepository.existsByFirNumber(fir.getFirNumber())) {
            throw new Exception("FIR number already exists");
        }
        
        existing.setFirNumber(fir.getFirNumber());
        existing.setCaseTitle(fir.getCaseTitle());
        existing.setCrimeType(fir.getCrimeType());
        existing.setCrimeDescription(fir.getCrimeDescription());
        existing.setCrimeDate(fir.getCrimeDate());
        existing.setCrimeTime(fir.getCrimeTime());
        existing.setCrimeLocation(fir.getCrimeLocation());
        existing.setPoliceStation(fir.getPoliceStation());
        existing.setCaseStatus(fir.getCaseStatus());
        existing.setDiaryNumber(fir.getDiaryNumber());
        existing.setDdPcReceiptNo(fir.getDdPcReceiptNo());
        
        return firRepository.save(existing);
    }
    
    public void updateStatus(Long firId, FIR.CaseStatus status) throws Exception {
        FIR fir = firRepository.findById(firId)
            .orElseThrow(() -> new Exception("FIR not found"));
        fir.setCaseStatus(status);
        firRepository.save(fir);
    }
    
    public void delete(Long id) {
        firRepository.deleteById(id);
    }
    
    public long count() {
        return firRepository.count();
    }
    
    public long countByStatus(FIR.CaseStatus status) {
        return firRepository.countByStatus(status);
    }
    
    // Suspect methods
    public Suspect addSuspect(Long firId, Suspect suspect) throws Exception {
        FIR fir = firRepository.findById(firId)
            .orElseThrow(() -> new Exception("FIR not found"));
        suspect.setFir(fir);
        return suspectRepository.save(suspect);
    }
    
    public List<Suspect> getSuspects(Long firId) {
        return suspectRepository.findByFirId(firId);
    }
    
    public void deleteSuspect(Long suspectId) {
        suspectRepository.deleteById(suspectId);
    }
    
    // Victim methods
    public Victim addVictim(Long firId, Victim victim) throws Exception {
        FIR fir = firRepository.findById(firId)
            .orElseThrow(() -> new Exception("FIR not found"));
        victim.setFir(fir);
        return victimRepository.save(victim);
    }
    
    public List<Victim> getVictims(Long firId) {
        return victimRepository.findByFirId(firId);
    }
    
    public void deleteVictim(Long victimId) {
        victimRepository.deleteById(victimId);
    }
    
    // Generate FIR number
    public String generateFirNumber(String policeStation) {
        long count = firRepository.count() + 1;
        int year = java.time.LocalDate.now().getYear();
        String stationCode = policeStation.substring(0, Math.min(3, policeStation.length())).toUpperCase();
        return String.format("FIR/%s/%d/%04d", stationCode, year, count);
    }
}
