package com.taskmanager.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InvitationResponse {
    private Long id;
    private Long projectId;
    private String projectName;
    private String invitedByName;
    private String status;
    private LocalDateTime createdAt;
}