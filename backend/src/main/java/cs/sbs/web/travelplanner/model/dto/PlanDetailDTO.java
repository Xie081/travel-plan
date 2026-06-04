package cs.sbs.web.travelplanner.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class PlanDetailDTO {
    private Long id;
    private String title;
    private String destination;
    private Integer days;
    private BigDecimal budget;
    private String rawInput;
    private String status;
    private String ownerName;
    private List<DayDTO> schedule;
    private List<CollaboratorDTO> collaborators;

    @Data @AllArgsConstructor @Builder
    public static class DayDTO {
        private Long id;
        private Integer dayNumber;
        private String theme;
        private String notes;
        private List<ItemDTO> items;
    }

    @Data @AllArgsConstructor @Builder
    public static class ItemDTO {
        private Long id;
        private String timeSlot;
        private String activity;
        private String locationName;
        private Double latitude;
        private Double longitude;
        private String notes;
        private BigDecimal estimatedCost;
        private BigDecimal actualCost;
    }

    @Data @AllArgsConstructor @Builder
    public static class CollaboratorDTO {
        private Long userId;
        private String username;
        private String role;
    }
}
