package com.taskmanager.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CommentRequest {
    @NotBlank(message = "Comment content is required")
    private String content;
}