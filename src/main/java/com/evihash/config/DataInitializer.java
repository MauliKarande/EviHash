package com.evihash.config;

import com.evihash.entity.Admin;
import com.evihash.entity.FAQ;
import com.evihash.repository.AdminRepository;
import com.evihash.repository.FAQRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private FAQRepository faqRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin if not exists
        if (!adminRepository.existsByUsername("admin")) {
            Admin admin = Admin.builder()
                .username("admin")
                .password(passwordEncoder.encode("Mauli$123"))
                .fullName("System Administrator")
                .email("admin@evihash.com")
                .gender(Admin.Gender.Male)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .address("EviHash Headquarters, Pune, Maharashtra")
                .build();
            
            adminRepository.save(admin);
            System.out.println("===========================================");
            System.out.println("Default Admin Created:");
            System.out.println("Username: admin");
            System.out.println("Password: Mauli$123");
            System.out.println("===========================================");
            
            // Create default FAQs
            createDefaultFAQs(admin);
        }
    }
    
    private void createDefaultFAQs(Admin admin) {
        if (faqRepository.count() == 0) {
            FAQ[] faqs = {
                FAQ.builder()
                    .question("What is SHA-256 hashing?")
                    .answer("SHA-256 (Secure Hash Algorithm 256-bit) is a cryptographic hash function that produces a unique 64-character hexadecimal string for any input. Even a tiny change in the input produces a completely different hash, making it perfect for verifying file integrity.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("How does evidence verification work?")
                    .answer("When evidence is uploaded, the system generates a SHA-256 hash of the file. During verification, the file is re-uploaded and a new hash is generated. If both hashes match exactly, the evidence is authentic. Any difference indicates tampering.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("What file types can be uploaded as evidence?")
                    .answer("EviHash supports multiple file types including images (JPG, PNG, GIF), videos (MP4, AVI, MOV), audio files (MP3, WAV), and documents (PDF, DOC, DOCX, TXT). Maximum file size is 100MB.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("Can I modify uploaded evidence?")
                    .answer("No, uploaded evidence cannot be modified or deleted. This ensures the chain of custody and maintains evidence integrity. Once uploaded, the evidence becomes permanent in the system.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("What does 'Authentic' vs 'Tampered' mean?")
                    .answer("'Authentic' means the file's hash matches the original hash exactly (100% match) - the file has not been altered. 'Tampered' means the hashes don't match, indicating the file has been modified since it was originally uploaded.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("How do I create a new FIR?")
                    .answer("To create a new FIR: 1) Login as Case Handler, 2) Go to FIR Management, 3) Click 'Create New FIR', 4) Fill in case details including crime type, location, date, and description, 5) Add suspect and victim information, 6) Submit the FIR.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("Who can access the system?")
                    .answer("There are two user roles: Admin and Case Handler. Admins can manage case handlers, FAQs, and view all data. Case Handlers can create FIRs, upload evidence, and perform verifications. Both roles have secure login with password protection.")
                    .createdByAdmin(admin)
                    .build(),
                    
                FAQ.builder()
                    .question("What are the password requirements?")
                    .answer("Passwords must be at least 8 characters long and include: one uppercase letter (A-Z), one lowercase letter (a-z), one digit (0-9), and one special character (!@#$%^&*). This ensures strong security.")
                    .createdByAdmin(admin)
                    .build()
            };
            
            for (FAQ faq : faqs) {
                faqRepository.save(faq);
            }
            
            System.out.println("Default FAQs created: " + faqs.length);
        }
    }
}
