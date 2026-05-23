package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "victim")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Victim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vic_id")
    private Long id;

    // ---- PPT required fields ----
    @Column(name = "vic_full_name", nullable = false, length = 50)
    @NotBlank(message = "Victim name is required")
    private String fullName;

    @Column(name = "vic_username", nullable = false, length = 50)
    @NotBlank(message = "Username is required")
    private String username;                        // PPT: vic_username

    @Column(name = "vic_password", nullable = false, length = 255)
    @NotBlank(message = "Password is required")
    private String password;                        // PPT: vic_password

    @Column(name = "vic_email", nullable = false, unique = true, length = 50)
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;                           // PPT: vic_email, UNIQUE

    @Column(name = "vic_gender", nullable = false, length = 1)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Gender is required")
    private Gender gender;

    @Column(name = "vic_date_of_birth", nullable = false)
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;                  // PPT: vic_date_of_birth

    @Column(name = "vic_address", columnDefinition = "TEXT")
    private String address;

    // ---- Extra app columns ----
    @Column(name = "vic_age")
    @Min(value = 0)  @Max(value = 150)
    private Integer age;

    @Column(name = "vic_mobile", length = 15)
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Invalid mobile number")
    private String mobile;

    @Column(name = "vic_parentage", length = 100)
    private String parentage;

    @Column(name = "vic_relation_with_accused", length = 100)
    private String relationWithAccused;

    @Column(name = "vic_created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fir_id", nullable = false)
    private FIR fir;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public enum Gender { M, F, O }
}
