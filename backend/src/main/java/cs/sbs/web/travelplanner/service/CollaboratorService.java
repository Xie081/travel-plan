package cs.sbs.web.travelplanner.service;

import cs.sbs.web.travelplanner.model.entity.PlanCollaborator;
import cs.sbs.web.travelplanner.model.entity.TravelPlan;
import cs.sbs.web.travelplanner.model.entity.User;
import cs.sbs.web.travelplanner.repository.CollaboratorRepository;
import cs.sbs.web.travelplanner.repository.TravelPlanRepository;
import cs.sbs.web.travelplanner.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollaboratorService {

    private final CollaboratorRepository collaboratorRepository;
    private final TravelPlanRepository travelPlanRepository;
    private final UserRepository userRepository;

    public List<PlanCollaborator> getCollaborators(Long planId) {
        return collaboratorRepository.findByPlanId(planId);
    }

    @Transactional
    public PlanCollaborator invite(Long planId, String username, String role, Long ownerId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        if (!plan.getUserId().equals(ownerId)) {
            throw new org.springframework.security.access.AccessDeniedException("Only the owner can invite collaborators");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        if (collaboratorRepository.existsByPlanIdAndUserId(planId, user.getId())) {
            throw new IllegalArgumentException("User is already a collaborator");
        }

        PlanCollaborator collaborator = PlanCollaborator.builder()
                .planId(planId)
                .userId(user.getId())
                .role(role != null ? role : "EDITOR")
                .build();
        return collaboratorRepository.save(collaborator);
    }

    @Transactional
    public void removeCollaborator(Long planId, Long userId, Long ownerId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        if (!plan.getUserId().equals(ownerId)) {
            throw new org.springframework.security.access.AccessDeniedException("Only the owner can remove collaborators");
        }

        collaboratorRepository.deleteByPlanIdAndUserId(planId, userId);
    }

    public boolean canEdit(Long planId, Long userId) {
        TravelPlan plan = travelPlanRepository.findById(planId).orElse(null);
        if (plan == null) return false;
        if (plan.getUserId().equals(userId)) return true;

        return collaboratorRepository.findByPlanIdAndUserId(planId, userId)
                .map(c -> "EDITOR".equals(c.getRole()))
                .orElse(false);
    }
}
