package com.evihash.service;

import com.evihash.entity.Admin;
import com.evihash.repository.AdminRepository;
import com.evihash.validator.PasswordConstraintValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AdminService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public Admin save(Admin admin) {
        if (admin.getId() == null) {
            // New admin - encode password
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        }
        return adminRepository.save(admin);
    }
    
    public Admin register(Admin admin) throws Exception {
        // Check if username exists
        if (adminRepository.existsByUsername(admin.getUsername())) {
            throw new Exception("Username already exists");
        }
        
        // Check if email exists
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new Exception("Email already exists");
        }
        
        // Validate password
        List<String> passwordErrors = PasswordConstraintValidator.validatePassword(admin.getPassword());
        if (!passwordErrors.isEmpty()) {
            throw new Exception("Password requirements not met: " + String.join(", ", passwordErrors));
        }
        
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        return adminRepository.save(admin);
    }
    
    public Optional<Admin> findById(Long id) {
        return adminRepository.findById(id);
    }
    
    public Optional<Admin> findByUsername(String username) {
        return adminRepository.findByUsername(username);
    }
    
    public List<Admin> findAll() {
        return adminRepository.findAll();
    }
    
    public Admin update(Admin admin) throws Exception {
        Admin existing = adminRepository.findById(admin.getId())
            .orElseThrow(() -> new Exception("Admin not found"));
        
        // Check username uniqueness
        if (!existing.getUsername().equals(admin.getUsername()) && 
            adminRepository.existsByUsername(admin.getUsername())) {
            throw new Exception("Username already exists");
        }
        
        // Check email uniqueness
        if (!existing.getEmail().equals(admin.getEmail()) && 
            adminRepository.existsByEmail(admin.getEmail())) {
            throw new Exception("Email already exists");
        }
        
        existing.setFullName(admin.getFullName());
        existing.setEmail(admin.getEmail());
        existing.setGender(admin.getGender());
        existing.setDateOfBirth(admin.getDateOfBirth());
        existing.setAddress(admin.getAddress());
        
        return adminRepository.save(existing);
    }
    
    public void updatePassword(Long adminId, String currentPassword, String newPassword) throws Exception {
        Admin admin = adminRepository.findById(adminId)
            .orElseThrow(() -> new Exception("Admin not found"));
        
        // Verify current password
        if (!passwordEncoder.matches(currentPassword, admin.getPassword())) {
            throw new Exception("Current password is incorrect");
        }
        
        // Validate new password
        List<String> passwordErrors = PasswordConstraintValidator.validatePassword(newPassword);
        if (!passwordErrors.isEmpty()) {
            throw new Exception("Password requirements not met: " + String.join(", ", passwordErrors));
        }
        
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
    }
    
    public void delete(Long id) {
        adminRepository.deleteById(id);
    }
    
    public long count() {
        return adminRepository.count();
    }
}
