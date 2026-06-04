package cs.sbs.web.travelplanner.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class PlanListDTO {
    private Long id;
    private String title;
    private String destination;
    private Integer days;
    private BigDecimal budget;
    private String status;
    private OffsetDateTime createdAt;
}
