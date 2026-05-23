package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "fir")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FIR {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fir_id")
    private Long id;
    
    @Column(name = "fir_number", nullable = false, unique = true, length = 50)
    @NotBlank(message = "FIR number is required")
    private String firNumber;
    
    @Column(name = "fir_case_title", nullable = false, length = 200)
    @NotBlank(message = "Case title is required")
    private String caseTitle;
    
    @Column(name = "fir_crime_type", nullable = false, length = 100)
    @NotBlank(message = "Crime type is required")
    private String crimeType;
    
    @Column(name = "fir_crime_description", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Crime description is required")
    private String crimeDescription;
    
    @Column(name = "fir_crime_date", nullable = false)
    @NotNull(message = "Crime date is required")
    private LocalDate crimeDate;
    
    @Column(name = "fir_crime_time")
    private LocalTime crimeTime;
    
    @Column(name = "fir_crime_location", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Crime location is required")
    private String crimeLocation;
    
    @Column(name = "fir_police_station", nullable = false, length = 150)
    @NotBlank(message = "Police station is required")
    private String policeStation;
    
    @Column(name = "fir_case_status")
    @Enumerated(EnumType.STRING)
    private CaseStatus caseStatus = CaseStatus.Open;
    
    @Column(name = "fir_registration_date", nullable = false)
    @NotNull(message = "Registration date is required")
    private LocalDate registrationDate;
    
    @Column(name = "fir_diary_number", length = 50)
    private String diaryNumber;
    
    @Column(name = "fir_dd_pc_receipt_no", length = 50)
    private String ddPcReceiptNo;
    
    @Column(name = "fir_year")
    private Integer year;
    
    @Column(name = "fir_created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "fir_updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "c_id", nullable = false)
    private CaseHandler createdBy;
    
    @OneToMany(mappedBy = "fir", cascade = CascadeType.ALL)
    private List<Suspect> suspects;
    
    @OneToMany(mappedBy = "fir", cascade = CascadeType.ALL)
    private List<Victim> victims;
    
    @OneToMany(mappedBy = "fir", cascade = CascadeType.ALL)
    private List<Evidence> evidences;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.year == null && this.registrationDate != null) {
            this.year = this.registrationDate.getYear();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public enum CaseStatus {
        Open, Closed, Under_Investigation
    }
}
