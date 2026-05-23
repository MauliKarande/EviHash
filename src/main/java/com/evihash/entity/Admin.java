package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "admin")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "a_id")
    private Long id;
    
    @Column(name = "a_username", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 100, message = "Username must be between 4 and 100 characters")
    private String username;
    
    @Column(name = "a_password", nullable = false)
    @NotBlank(message = "Password is required")
    private String password;
    
    @Column(name = "a_full_name", nullable = false, length = 100)
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @Column(name = "a_email", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;
    
    @Column(name = "a_gender", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    @Column(name = "a_date_of_birth", nullable = false)
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    @Column(name = "a_address", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Address is required")
    private String address;
    
    @Column(name = "a_created_at")
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "createdByAdmin", cascade = CascadeType.ALL)
    private List<CaseHandler> caseHandlers;
    
    @OneToMany(mappedBy = "createdByAdmin", cascade = CascadeType.ALL)
    private List<FAQ> faqs;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    
    public enum Gender {
        Male, Female, Other
    }
}
