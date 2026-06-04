package cs.sbs.web.travelplanner.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "plan_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PlanItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "day_id", nullable = false)
    private Long dayId;

    @Column(name = "time_slot", length = 20)
    private String timeSlot;

    @Column(nullable = false, length = 500)
    private String activity;

    @Column(name = "location_name", length = 200)
    private String locationName;

    private Double latitude;

    private Double longitude;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 10, scale = 2)
    private BigDecimal actualCost;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;
}
