package com.example.ticket.log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/** t_operation_log（操作日志表）：op_type 取 SUBMIT／ACCEPT／REPLY／CLOSE／KB_EDIT。 */
@TableName("t_operation_log")
public class OperationLog {

    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;
    private Long operatorId;
    private String opType;
    private Long targetId;
    private LocalDateTime opTime;

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public String getOpType() { return opType; }
    public void setOpType(String opType) { this.opType = opType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public LocalDateTime getOpTime() { return opTime; }
    public void setOpTime(LocalDateTime opTime) { this.opTime = opTime; }
}
