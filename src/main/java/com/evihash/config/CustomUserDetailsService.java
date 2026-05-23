package com.evihash.config;

import com.evihash.entity.Admin;
import com.evihash.entity.CaseHandler;
import com.evihash.repository.AdminRepository;
import com.evihash.repository.CaseHandlerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private CaseHandlerRepository caseHandlerRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // First check if it's an admin
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            return new CustomUserDetails(
                admin.getId(),
                admin.getUsername(),
                admin.getPassword(),
                admin.getFullName(),
                admin.getEmail(),
                "ADMIN"
            );
        }
        
        // Then check if it's a case handler
        Optional<CaseHandler> handlerOpt = caseHandlerRepository.findByUsername(username);
        if (handlerOpt.isPresent()) {
            CaseHandler handler = handlerOpt.get();
            return new CustomUserDetails(
                handler.getId(),
                handler.getUsername(),
                handler.getPassword(),
                handler.getFullName(),
                handler.getEmail(),
                "HANDLER"
            );
        }
        
        throw new UsernameNotFoundException("User not found: " + username);
    }
}
