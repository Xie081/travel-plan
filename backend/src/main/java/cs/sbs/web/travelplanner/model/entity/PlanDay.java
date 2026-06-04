package cs.sbs.web.travelplanner.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "plan_days")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PlanDay {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "day_number", nullable = false)
    private Integer dayNumber;

    @Column(length = 200)
    private String theme;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
