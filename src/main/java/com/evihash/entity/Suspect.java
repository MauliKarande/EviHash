package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "suspect")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Suspect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sus_id")
    private Long id;

    // ---- PPT required fields ----
    @Column(name = "sus_full_name", nullable = false, length = 50)
    @NotBlank(message = "Suspect name is required")
    private String fullName;

    @Column(name = "sus_email", length = 50)
    @Email(message = "Please provide a valid email")
    private String email;                           // PPT: sus_email, NULL allowed

    @Column(name = "sus_gender", nullable = false, length = 1)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Gender is required")
    private Gender gender;

    @Column(name = "sus_date_of_birth", nullable = false)
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;                  // PPT: sus_date_of_birth

    @Column(name = "sus_address", columnDefinition = "TEXT")
    private String address;

    // ---- Extra app columns (kept for form use) ----
    @Column(name = "sus_age")
    @Min(value = 0)  @Max(value = 150)
    private Integer age;

    @Column(name = "sus_mobile", length = 15)
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Invalid mobile number")
    private String mobile;

    @Column(name = "sus_created_at")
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
