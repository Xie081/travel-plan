package cs.sbs.web.travelplanner.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data @AllArgsConstructor @Builder
public class BudgetOverviewDTO {
    private BigDecimal totalEstimated;
    private BigDecimal totalActual;
    private Map<Integer, DayBudget> byDay;
    private List<CategoryBudget> byCategory;

    @Data @AllArgsConstructor @Builder
    public static class DayBudget {
        private String theme;
        private BigDecimal estimated;
        private BigDecimal actual;
    }

    @Data @AllArgsConstructor @Builder
    public static class CategoryBudget {
        private String category;
        private BigDecimal estimated;
        private BigDecimal actual;
    }
}
