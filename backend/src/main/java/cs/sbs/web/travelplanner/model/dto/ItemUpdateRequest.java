package cs.sbs.web.travelplanner.model.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ItemUpdateRequest {
    private String timeSlot;
    private String activity;
    private String locationName;
    private Double latitude;
    private Double longitude;
    private String notes;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
}
