package com.example.ticket.ticket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/** t_message（会话记录表）：工单下的每条消息，按 send_time 升序展示以支撑溯源。 */
@TableName("t_message")
public class Message {

    @TableId(value = "msg_id", type = IdType.AUTO)
    private Long msgId;
    private Long ticketId;
    private Long senderId;
    private String content;
    private LocalDateTime sendTime;
    /** 展示用账号名，由会话查询联表 t_user 回填，不落库。 */
    @TableField(exist = false)
    private String senderName;

    public Long getMsgId() { return msgId; }
    public void setMsgId(Long msgId) { this.msgId = msgId; }
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getSendTime() { return sendTime; }
    public void setSendTime(LocalDateTime sendTime) { this.sendTime = sendTime; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
}
