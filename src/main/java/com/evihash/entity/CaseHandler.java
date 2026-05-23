package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "case_handler")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseHandler {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "c_id")
    private Long id;
    
    @Column(name = "c_username", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 100, message = "Username must be between 4 and 100 characters")
    private String username;
    
    @Column(name = "c_password", nullable = false)
    @NotBlank(message = "Password is required")
    private String password;
    
    @Column(name = "c_full_name", nullable = false, length = 100)
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @Column(name = "c_email", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;
    
    @Column(name = "c_gender", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    @Column(name = "c_date_of_birth", nullable = false)
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    @Column(name = "c_address", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Address is required")
    private String address;
    
    @Column(name = "c_designation", length = 100)
    private String designation;
    
    @Column(name = "c_badge_number", length = 50)
    private String badgeNumber;
    
    @Column(name = "c_created_at")
    private LocalDateTime createdAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "a_id")
    private Admin createdByAdmin;
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL)
    private List<FIR> firs;
    
    @OneToMany(mappedBy = "uploadedBy", cascade = CascadeType.ALL)
    private List<Evidence> evidences;
    
    @OneToMany(mappedBy = "verifiedBy", cascade = CascadeType.ALL)
    private List<VerificationLog> verificationLogs;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    
    public enum Gender {
        Male, Female, Other
    }
}
