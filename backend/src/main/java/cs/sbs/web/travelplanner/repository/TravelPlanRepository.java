package cs.sbs.web.travelplanner.repository;

import cs.sbs.web.travelplanner.model.entity.TravelPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TravelPlanRepository extends JpaRepository<TravelPlan, Long> {

    List<TravelPlan> findByUserIdOrderByUpdatedAtDesc(Long userId);

    @Query("SELECT tp FROM TravelPlan tp JOIN PlanCollaborator pc ON pc.planId = tp.id WHERE pc.userId = :userId")
    List<TravelPlan> findCollaboratedPlans(@Param("userId") Long userId);
}
