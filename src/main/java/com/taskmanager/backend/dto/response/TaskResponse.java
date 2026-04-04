package com.taskmanager.backend.dto.response;

import com.taskmanager.backend.enums.Priority;
import com.taskmanager.backend.enums.TaskStatus;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private LocalDate deadline;
    private UserResponse assignedTo;
    private Long projectId;
    private String projectName;
    private Long createdByProjectOwnerId;
    private boolean canModify;
    private boolean canDelete;
}