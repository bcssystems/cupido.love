package com.corazonmio.cupido.domain.audit;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.audit.entity.AuditEvent;
import com.corazonmio.cupido.domain.audit.enums.AuditAction;
import com.corazonmio.cupido.domain.identityaccess.user.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {
    private final AuditEventRepository auditEventRepository;
    private final UserService userService;

    @Override
    @Transactional
    public void record(UUID actorUserId, AuditAction action, String targetType, UUID targetId) {
        auditEventRepository.save(new AuditEvent(
                actorUserId == null ? null : userService.getUserByIdOrThrow(actorUserId),
                action, targetType, targetId));
    }
}
