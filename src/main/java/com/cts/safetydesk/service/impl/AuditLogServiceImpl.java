package com.cts.safetydesk.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.dto.response.AuditLogResponse;
import com.cts.safetydesk.entity.AuditLog;
import com.cts.safetydesk.repository.AuditLogRepository;
import com.cts.safetydesk.repository.spec.AuditLogSpecification;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.util.SimplePdfBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // ===== WRITE (existing) =====
    @Override
    @Transactional
    public void record(Long userId, String action, String entityType, Long recordId) {
        AuditLog entry = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .recordId(recordId)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(entry);
        log.info("Audit recorded: action={}, entityType={}, recordId={}, byUser={}",
                action, entityType, recordId, userId);
    }

    // ===== READ (Story 11) =====
    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> search(Long userId, String entityType, Long recordId, String action,
                                         LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable) {
        var spec = AuditLogSpecification.build(userId, entityType, recordId, action, fromDate, toDate);
        return auditLogRepository.findAll(spec, pageable).map(this::toResponse);
    }

    // ===== EXPORT: CSV (Story 11) =====
    @Override
    @Transactional(readOnly = true)
    public String exportCsv(Long userId, String entityType, Long recordId, String action,
                            LocalDateTime fromDate, LocalDateTime toDate) {
        var spec = AuditLogSpecification.build(userId, entityType, recordId, action, fromDate, toDate);
        List<AuditLog> rows = auditLogRepository.findAll(spec);

        StringBuilder sb = new StringBuilder();
        sb.append("AuditID,UserID,Action,EntityType,RecordID,Timestamp\n");
        for (AuditLog a : rows) {
            sb.append(a.getAuditId()).append(',')
              .append(a.getUserId()).append(',')
              .append(csv(a.getAction())).append(',')
              .append(csv(a.getEntityType())).append(',')
              .append(a.getRecordId()).append(',')
              .append(a.getTimestamp()).append('\n');
        }
        return sb.toString();
    }

    // ===== EXPORT: PDF (Story 11) =====
    @Override
    @Transactional(readOnly = true)
    public byte[] exportPdf(Long userId, String entityType, Long recordId, String action,
                            LocalDateTime fromDate, LocalDateTime toDate) {
        var spec = AuditLogSpecification.build(userId, entityType, recordId, action, fromDate, toDate);
        List<AuditLog> rows = auditLogRepository.findAll(spec);

        List<String> lines = new java.util.ArrayList<>();
        lines.add("Generated: " + LocalDateTime.now());
        lines.add("Entries: " + rows.size());
        lines.add("AuditID | UserID | Action | EntityType | RecordID | Timestamp");
        for (AuditLog a : rows) {
            lines.add(a.getAuditId() + " | "
                    + a.getUserId() + " | "
                    + a.getAction() + " | "
                    + a.getEntityType() + " | "
                    + a.getRecordId() + " | "
                    + a.getTimestamp());
        }
        return SimplePdfBuilder.build("SafetyDesk Audit Report", lines);
    }

    // --- helpers ---

    private AuditLogResponse toResponse(AuditLog a) {
        return AuditLogResponse.builder()
                .auditId(a.getAuditId())
                .userId(a.getUserId())
                .action(a.getAction())
                .entityType(a.getEntityType())
                .recordId(a.getRecordId())
                .timestamp(a.getTimestamp())
                .build();
    }

    // CSV-escape: wrap in quotes if it contains a comma/quote/newline
    private String csv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

}
