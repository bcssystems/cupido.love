package com.corazonmio.cupido.domain.audit;

import java.util.UUID;

import com.corazonmio.cupido.domain.audit.enums.AuditAction;

public interface AuditService {
    void record(UUID actorUserId, AuditAction action, String targetType, UUID targetId);
}
