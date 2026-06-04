package cs.sbs.web.travelplanner.repository;

import cs.sbs.web.travelplanner.model.entity.PlanCollaborator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CollaboratorRepository extends JpaRepository<PlanCollaborator, Long> {
    List<PlanCollaborator> findByPlanId(Long planId);
    Optional<PlanCollaborator> findByPlanIdAndUserId(Long planId, Long userId);
    boolean existsByPlanIdAndUserId(Long planId, Long userId);
    void deleteByPlanIdAndUserId(Long planId, Long userId);
}
