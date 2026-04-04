package com.taskmanager.backend.repository;

import com.taskmanager.backend.entity.ProjectInvitation;
import com.taskmanager.backend.entity.User;
import com.taskmanager.backend.enums.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvitationRepository extends JpaRepository<ProjectInvitation, Long> {
    List<ProjectInvitation> findByInvitedUserAndStatus(User user, InvitationStatus status);
    Optional<ProjectInvitation> findByProjectIdAndInvitedUserIdAndStatus(
            Long projectId, Long userId, InvitationStatus status);
    boolean existsByProjectIdAndInvitedUserIdAndStatus(
            Long projectId, Long userId, InvitationStatus status);
}