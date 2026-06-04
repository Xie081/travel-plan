package cs.sbs.web.travelplanner.repository;

import cs.sbs.web.travelplanner.model.entity.PlanDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanDayRepository extends JpaRepository<PlanDay, Long> {
    List<PlanDay> findByPlanIdOrderByDayNumberAsc(Long planId);
}
