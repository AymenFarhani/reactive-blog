package com.reactive.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CommentDto(
        Long id,

        @NotBlank(message = "Comment content is mandatory")
        @Size(min = 3, max = 1000, message = "Comment must be between 3 and 1000 characters")
        String content,

        LocalDateTime creationDate,
        LocalDateTime updatedDate,
        Long postId
) {
    public CommentDto(String content, Long postId) {
        this(null, content, null, null, postId);
    }
}