package com.taskmanager.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProjectRequest {
    @NotBlank(message = "Project name is required")
    private String name;
    private String description;
}