package com.corazonmio.cupido.domain.audit;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.audit.entity.AuditEvent;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {
}
