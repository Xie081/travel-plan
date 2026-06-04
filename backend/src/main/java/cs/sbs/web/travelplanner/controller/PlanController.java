package cs.sbs.web.travelplanner.controller;

import cs.sbs.web.travelplanner.model.dto.*;
import cs.sbs.web.travelplanner.model.entity.*;
import cs.sbs.web.travelplanner.repository.TravelPlanRepository;
import cs.sbs.web.travelplanner.security.UserDetailsImpl;
import cs.sbs.web.travelplanner.service.CollaboratorService;
import cs.sbs.web.travelplanner.service.TravelPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final TravelPlanService travelPlanService;
    private final TravelPlanRepository travelPlanRepository;
    private final CollaboratorService collaboratorService;

    @PostMapping("/generate")
    public ResponseEntity<PlanDetailDTO> generate(
            @Valid @RequestBody PlanGenerateRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        TravelPlan plan = travelPlanService.generatePlan(request.getUserInput(), userDetails.getUserId());
        return ResponseEntity.ok(travelPlanService.getPlanDetail(plan.getId()));
    }

    @GetMapping
    public ResponseEntity<List<PlanListDTO>> listPlans(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Long userId = userDetails.getUserId();
        List<TravelPlan> myPlans = travelPlanRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        List<TravelPlan> collabPlans = travelPlanRepository.findCollaboratedPlans(userId);

        List<PlanListDTO> result = myPlans.stream().map(this::toListDTO).toList();
        List<PlanListDTO> collabResult = collabPlans.stream()
                .filter(p -> !p.getUserId().equals(userId))
                .map(this::toListDTO)
                .toList();

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanDetailDTO> getPlan(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        travelPlanService.checkAccess(id, userDetails.getUserId());
        return ResponseEntity.ok(travelPlanService.getPlanDetail(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TravelPlan> updatePlan(
            @PathVariable Long id,
            @RequestBody Map<String, String> updates,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        travelPlanService.checkAccess(id, userDetails.getUserId());
        TravelPlan plan = travelPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        if (updates.containsKey("title")) plan.setTitle(updates.get("title"));
        if (updates.containsKey("destination")) plan.setDestination(updates.get("destination"));

        return ResponseEntity.ok(travelPlanRepository.save(plan));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlan(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        TravelPlan plan = travelPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        if (!plan.getUserId().equals(userDetails.getUserId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only owner can delete");
        }
        travelPlanRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Plan Items
    @PostMapping("/{planId}/days/{dayId}/items")
    public ResponseEntity<PlanItem> addItem(
            @PathVariable Long planId, @PathVariable Long dayId,
            @Valid @RequestBody ItemCreateRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        travelPlanService.checkAccess(planId, userDetails.getUserId());
        return ResponseEntity.ok(travelPlanService.addItem(dayId,
                request.getTimeSlot(), request.getActivity(),
                request.getLocationName(), request.getLatitude(), request.getLongitude(),
                request.getNotes(), request.getEstimatedCost()));
    }

    @PutMapping("/{planId}/days/{dayId}/items/{itemId}")
    public ResponseEntity<PlanItem> updateItem(
            @PathVariable Long planId, @PathVariable Long dayId,
            @PathVariable Long itemId, @Valid @RequestBody ItemUpdateRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        travelPlanService.checkAccess(planId, userDetails.getUserId());
        return ResponseEntity.ok(travelPlanService.updateItem(itemId,
                request.getTimeSlot(), request.getActivity(),
                request.getLocationName(), request.getLatitude(), request.getLongitude(),
                request.getNotes(), request.getEstimatedCost(), request.getActualCost()));
    }

    @DeleteMapping("/{planId}/days/{dayId}/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long planId, @PathVariable Long dayId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        travelPlanService.checkAccess(planId, userDetails.getUserId());
        travelPlanService.deleteItem(itemId);
        return ResponseEntity.noContent().build();
    }

    // Budget
    @GetMapping("/{id}/budget")
    public ResponseEntity<BudgetOverviewDTO> getBudget(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        travelPlanService.checkAccess(id, userDetails.getUserId());
        return ResponseEntity.ok(travelPlanService.getBudgetOverview(id));
    }

    private PlanListDTO toListDTO(TravelPlan p) {
        PlanListDTO dto = new PlanListDTO();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setDestination(p.getDestination());
        dto.setDays(p.getDays());
        dto.setBudget(p.getBudget());
        dto.setStatus(p.getStatus());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }
}
