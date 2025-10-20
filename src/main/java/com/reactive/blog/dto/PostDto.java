package com.reactive.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record PostDto(
        Long id,

        @NotBlank(message = "Title is mandatory")
        @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
        String title,

        @NotBlank(message = "Content is mandatory")
        @Size(min = 10, message = "Content must be at least 10 characters")
        String content,

        LocalDateTime creationDate,
        LocalDateTime updatedDate,
        List<CommentDto> comments
) {
    public PostDto {
        if (comments == null) {
            comments = List.of();
        }
    }

    public PostDto(String title, String content) {
        this(null, title, content, null, null, List.of());
    }
}