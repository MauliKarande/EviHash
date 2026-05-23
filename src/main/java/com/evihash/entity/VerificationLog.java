package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "verification_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vlog_id")
    private Long id;

    // ---- PPT required fields ----
    @Column(name = "vlog_status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    private VerificationStatus status;

    @Column(name = "vlog_match_percentage", nullable = false, precision = 5, scale = 2)
    @NotNull(message = "Match percentage is required")
    @DecimalMin("0.00") @DecimalMax("100.00")
    private BigDecimal matchPercentage;

    @Column(name = "vlog_regenerated_hash", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Regenerated hash is required")
    private String regeneratedHash;

    /** PPT column name is vlog_date_of_birth – stores the verification date */
    @Column(name = "vlog_date_of_birth", nullable = false)
    @NotNull(message = "Verification date is required")
    private LocalDate verificationDate;             // mapped to PPT's vlog_date_of_birth

    // ---- Extra app columns ----
    @Column(name = "vlog_original_hash", length = 64)
    private String originalHash;

    @Column(name = "vlog_verified_at")
    private LocalDateTime verifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ev_id", nullable = false)
    private Evidence evidence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "c_id", nullable = false)
    private CaseHandler verifiedBy;

    @PrePersist
    protected void onCreate() {
        this.verifiedAt = LocalDateTime.now();
        if (this.verificationDate == null)
            this.verificationDate = LocalDate.now();
    }

    public enum VerificationStatus { Authentic, Tampered }
}
