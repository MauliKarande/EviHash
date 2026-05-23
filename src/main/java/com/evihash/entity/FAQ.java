package com.evihash.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "faq")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FAQ {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "faq_id")
    private Long id;
    
    @Column(name = "faq_question", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Question is required")
    private String question;
    
    @Column(name = "faq_answer", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Answer is required")
    private String answer;
    
    @Column(name = "faq_created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "faq_updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "a_id", nullable = false)
    private Admin createdByAdmin;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
