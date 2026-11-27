package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.Role;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long ticketId,
        Long authorId,
        String authorName,
        Role authorRole,
        String body,
        boolean internalNote,
        Instant createdAt
) {
}
