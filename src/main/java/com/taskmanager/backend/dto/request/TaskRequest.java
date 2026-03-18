package com.taskmanager.backend.dto.request;

import com.taskmanager.backend.enums.Priority;
import com.taskmanager.backend.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TaskRequest {
    @NotBlank(message = "Task title is required")
    private String title;
    private String description;
    private TaskStatus status = TaskStatus.TODO;
    private Priority priority = Priority.MEDIUM;
    private LocalDate deadline;
    private Long assignedToId;
}