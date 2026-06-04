package cs.sbs.web.travelplanner.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "travel_plans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TravelPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 200)
    private String title;

    @Column(nullable = false, length = 200)
    private String destination;

    @Column(nullable = false)
    private Integer days;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(columnDefinition = "jsonb")
    private String preferences;

    @Column(name = "raw_input")
    private String rawInput;

    @Column(name = "ai_response", columnDefinition = "jsonb")
    private String aiResponse;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "DRAFT";

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
