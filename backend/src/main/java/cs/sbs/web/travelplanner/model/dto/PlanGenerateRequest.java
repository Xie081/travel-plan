package cs.sbs.web.travelplanner.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlanGenerateRequest {
    @NotBlank
    private String userInput;
}
