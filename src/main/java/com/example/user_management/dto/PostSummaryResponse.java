package com.example.user_management.dto;

import java.time.LocalDateTime;

public record PostSummaryResponse(
        Long id,
        Long userId,
        Long communityId,
        String title,
        String content,
        LocalDateTime createdAt,
        long score,
        long commentCount
) {
}