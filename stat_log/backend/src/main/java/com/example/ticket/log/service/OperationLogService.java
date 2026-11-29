package com.example.ticket.log.service;

import com.example.ticket.log.entity.OperationLog;
import com.example.ticket.ticket.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作日志：SUBMIT／ACCEPT／REPLY／CLOSE／KB_EDIT 五类操作各写一条，
 * target_id 记录工单 ID 或知识库条目 ID，用于审计与溯源。
 */
@Service
public class OperationLogService {

    private final OperationLogMapper logMapper;

    public OperationLogService(OperationLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    @Transactional
    public void write(long operatorId, String opType, long targetId) {
        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOpType(opType);
        log.setTargetId(targetId);
        logMapper.insert(log);
    }
}
