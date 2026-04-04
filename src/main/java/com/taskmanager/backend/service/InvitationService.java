package com.taskmanager.backend.service;

import com.taskmanager.backend.dto.request.InviteRequest;
import com.taskmanager.backend.dto.response.InvitationResponse;
import com.taskmanager.backend.entity.Project;
import com.taskmanager.backend.entity.ProjectInvitation;
import com.taskmanager.backend.entity.User;
import com.taskmanager.backend.enums.InvitationStatus;
import com.taskmanager.backend.repository.InvitationRepository;
import com.taskmanager.backend.repository.ProjectRepository;
import com.taskmanager.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final ProjectService projectService;

    public void inviteMember(Long projectId, InviteRequest request) {
        User currentUser = userService.getCurrentUser();

        User invitedUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("No user found with email: " + request.getEmail()));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (invitationRepository.existsByProjectIdAndInvitedUserIdAndStatus(
                projectId, invitedUser.getId(), InvitationStatus.PENDING)) {
            throw new RuntimeException("Invitation already sent to this user");
        }

        if (project.getMembers().stream().anyMatch(m -> m.getId().equals(invitedUser.getId()))) {
            throw new RuntimeException("User is already a member of this project");
        }

        ProjectInvitation invitation = ProjectInvitation.builder()
                .project(project)
                .invitedUser(invitedUser)
                .invitedBy(currentUser)
                .status(InvitationStatus.PENDING)
                .build();

        invitationRepository.save(invitation);

        notificationService.notify(invitedUser,
                "You have been invited to join project: " + project.getName()
                        + " by " + currentUser.getName()
                        + ". Invitation ID: " + invitation.getId());
    }

    public List<InvitationResponse> getMyPendingInvitations() {
        User currentUser = userService.getCurrentUser();
        return invitationRepository
                .findByInvitedUserAndStatus(currentUser, InvitationStatus.PENDING)
                .stream().map(this::toResponse).toList();
    }

    public void acceptInvitation(Long invitationId) {
        User currentUser = userService.getCurrentUser();

        ProjectInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Invitation not found"));

        if (!invitation.getInvitedUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Not authorized");
        }

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.save(invitation);

        Project project = invitation.getProject();
        project.getMembers().add(currentUser);
        projectRepository.save(project);

        notificationService.notify(invitation.getInvitedBy(),
                currentUser.getName() + " accepted your invitation to join: "
                        + project.getName());
    }

    public void declineInvitation(Long invitationId) {
        User currentUser = userService.getCurrentUser();

        ProjectInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Invitation not found"));

        if (!invitation.getInvitedUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Not authorized");
        }

        invitation.setStatus(InvitationStatus.DECLINED);
        invitationRepository.save(invitation);
    }

    private InvitationResponse toResponse(ProjectInvitation invitation) {
        return InvitationResponse.builder()
                .id(invitation.getId())
                .projectId(invitation.getProject().getId())
                .projectName(invitation.getProject().getName())
                .invitedByName(invitation.getInvitedBy().getName())
                .status(invitation.getStatus().name())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}