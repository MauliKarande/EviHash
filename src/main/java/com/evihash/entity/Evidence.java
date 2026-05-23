package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "evidence")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ev_id")
    private Long id;

    // ---- PPT required fields ----
    @Column(name = "ev_file_type", nullable = false, length = 50)
    @NotBlank(message = "File type is required")
    private String fileType;

    @Column(name = "ev_sha256_hash", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "SHA-256 hash is required")
    private String sha256Hash;

    @Column(name = "ev_verification_count")
    private Integer verificationCount = 0;

    @Column(name = "ev_address", columnDefinition = "TEXT")
    private String address;                         // PPT: ev_address (storage address)

    // ---- Extra app columns ----
    @Column(name = "ev_file_name", length = 255)
    private String fileName;

    @Column(name = "ev_file_path", length = 500)
    private String filePath;

    @Column(name = "ev_file_size")
    private Long fileSize;

    @Column(name = "ev_uploaded_at")
    private LocalDateTime uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fir_id", nullable = false)
    private FIR fir;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "c_id", nullable = false)
    private CaseHandler uploadedBy;

    @OneToMany(mappedBy = "evidence", cascade = CascadeType.ALL)
    private List<VerificationLog> verificationLogs;

    @PrePersist
    protected void onCreate() {
        this.uploadedAt = LocalDateTime.now();
        if (this.verificationCount == null) this.verificationCount = 0;
    }

    public void incrementVerificationCount() {
        this.verificationCount++;
    }
}
