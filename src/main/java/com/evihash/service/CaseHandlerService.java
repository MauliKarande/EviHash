package com.evihash.service;

import com.evihash.entity.Admin;
import com.evihash.entity.CaseHandler;
import com.evihash.repository.CaseHandlerRepository;
import com.evihash.validator.PasswordConstraintValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CaseHandlerService {
    
    @Autowired
    private CaseHandlerRepository caseHandlerRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public CaseHandler save(CaseHandler handler, Admin createdBy) throws Exception {
        // Check if username exists
        if (caseHandlerRepository.existsByUsername(handler.getUsername())) {
            throw new Exception("Username already exists");
        }
        
        // Check if email exists
        if (caseHandlerRepository.existsByEmail(handler.getEmail())) {
            throw new Exception("Email already exists");
        }
        
        // Validate password
        List<String> passwordErrors = PasswordConstraintValidator.validatePassword(handler.getPassword());
        if (!passwordErrors.isEmpty()) {
            throw new Exception("Password requirements not met: " + String.join(", ", passwordErrors));
        }
        
        handler.setPassword(passwordEncoder.encode(handler.getPassword()));
        handler.setCreatedByAdmin(createdBy);
        return caseHandlerRepository.save(handler);
    }
    
    public Optional<CaseHandler> findById(Long id) {
        return caseHandlerRepository.findById(id);
    }
    
    public Optional<CaseHandler> findByUsername(String username) {
        return caseHandlerRepository.findByUsername(username);
    }
    
    public List<CaseHandler> findAll() {
        return caseHandlerRepository.findAll();
    }
    
    public List<CaseHandler> findByAdminId(Long adminId) {
        return caseHandlerRepository.findByCreatedByAdminId(adminId);
    }
    
    public CaseHandler update(CaseHandler handler) throws Exception {
        CaseHandler existing = caseHandlerRepository.findById(handler.getId())
            .orElseThrow(() -> new Exception("Case Handler not found"));
        
        // Check username uniqueness
        if (!existing.getUsername().equals(handler.getUsername()) && 
            caseHandlerRepository.existsByUsername(handler.getUsername())) {
            throw new Exception("Username already exists");
        }
        
        // Check email uniqueness
        if (!existing.getEmail().equals(handler.getEmail()) && 
            caseHandlerRepository.existsByEmail(handler.getEmail())) {
            throw new Exception("Email already exists");
        }
        
        existing.setFullName(handler.getFullName());
        existing.setEmail(handler.getEmail());
        existing.setGender(handler.getGender());
        existing.setDateOfBirth(handler.getDateOfBirth());
        existing.setAddress(handler.getAddress());
        existing.setDesignation(handler.getDesignation());
        existing.setBadgeNumber(handler.getBadgeNumber());
        
        return caseHandlerRepository.save(existing);
    }
    
    public void updatePassword(Long handlerId, String currentPassword, String newPassword) throws Exception {
        CaseHandler handler = caseHandlerRepository.findById(handlerId)
            .orElseThrow(() -> new Exception("Case Handler not found"));
        
        // Verify current password
        if (!passwordEncoder.matches(currentPassword, handler.getPassword())) {
            throw new Exception("Current password is incorrect");
        }
        
        // Validate new password
        List<String> passwordErrors = PasswordConstraintValidator.validatePassword(newPassword);
        if (!passwordErrors.isEmpty()) {
            throw new Exception("Password requirements not met: " + String.join(", ", passwordErrors));
        }
        
        handler.setPassword(passwordEncoder.encode(newPassword));
        caseHandlerRepository.save(handler);
    }
    
    public void delete(Long id) throws Exception {
        CaseHandler handler = caseHandlerRepository.findById(id)
            .orElseThrow(() -> new Exception("Case Handler not found"));
        caseHandlerRepository.delete(handler);
    }
    
    public long count() {
        return caseHandlerRepository.count();
    }
}
