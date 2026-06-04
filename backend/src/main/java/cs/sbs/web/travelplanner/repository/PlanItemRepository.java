package cs.sbs.web.travelplanner.repository;

import cs.sbs.web.travelplanner.model.entity.PlanItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanItemRepository extends JpaRepository<PlanItem, Long> {
    List<PlanItem> findByDayIdOrderBySortOrderAsc(Long dayId);

    List<PlanItem> findByDayIdIn(List<Long> dayIds);
}
