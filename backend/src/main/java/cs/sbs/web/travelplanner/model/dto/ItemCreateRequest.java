package cs.sbs.web.travelplanner.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemCreateRequest {
    @NotBlank
    private String timeSlot;

    @NotBlank
    private String activity;

    private String locationName;
    private Double latitude;
    private Double longitude;
    private String notes;
    private BigDecimal estimatedCost;
}
