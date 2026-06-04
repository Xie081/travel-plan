package cs.sbs.web.travelplanner.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InviteRequest {
    @NotBlank
    private String username;

    private String role = "EDITOR";
}
