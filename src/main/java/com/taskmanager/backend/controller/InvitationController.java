package com.taskmanager.backend.controller;

import com.taskmanager.backend.dto.request.InviteRequest;
import com.taskmanager.backend.dto.response.InvitationResponse;
import com.taskmanager.backend.service.InvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invitations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InvitationController {

    private final InvitationService invitationService;

    @PostMapping("/projects/{projectId}/invite")
    public ResponseEntity<Void> invite(
            @PathVariable Long projectId,
            @Valid @RequestBody InviteRequest request) {
        invitationService.inviteMember(projectId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<InvitationResponse>> getMyInvitations() {
        return ResponseEntity.ok(invitationService.getMyPendingInvitations());
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<Void> accept(@PathVariable Long id) {
        invitationService.acceptInvitation(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/decline")
    public ResponseEntity<Void> decline(@PathVariable Long id) {
        invitationService.declineInvitation(id);
        return ResponseEntity.ok().build();
    }
}