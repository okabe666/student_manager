package com.example.studentmanager.dto;

import com.example.studentmanager.entity.OperationLog;
import com.example.studentmanager.entity.OperationType;
import java.time.LocalDateTime;

public record OperationLogResponse(
        Long id,
        String username,
        String realName,
        OperationType operationType,
        String module,
        String content,
        String ipAddress,
        LocalDateTime createdAt
) {
    public static OperationLogResponse from(OperationLog item) {
        return new OperationLogResponse(
                item.getId(),
                item.getUsername(),
                item.getRealName(),
                item.getOperationType(),
                item.getModule(),
                item.getContent(),
                item.getIpAddress(),
                item.getCreatedAt()
        );
    }
}
