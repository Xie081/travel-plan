package cs.sbs.web.travelplanner.controller;

import cs.sbs.web.travelplanner.model.dto.InviteRequest;
import cs.sbs.web.travelplanner.model.entity.PlanCollaborator;
import cs.sbs.web.travelplanner.security.UserDetailsImpl;
import cs.sbs.web.travelplanner.service.CollaboratorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans/{planId}/collaborators")
@RequiredArgsConstructor
public class CollaboratorController {

    private final CollaboratorService collaboratorService;

    @GetMapping
    public ResponseEntity<List<PlanCollaborator>> getCollaborators(@PathVariable Long planId) {
        return ResponseEntity.ok(collaboratorService.getCollaborators(planId));
    }

    @PostMapping
    public ResponseEntity<PlanCollaborator> invite(
            @PathVariable Long planId,
            @Valid @RequestBody InviteRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(
                collaboratorService.invite(planId, request.getUsername(), request.getRole(), userDetails.getUserId()));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long planId,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        collaboratorService.removeCollaborator(planId, userId, userDetails.getUserId());
        return ResponseEntity.noContent().build();
    }
}
