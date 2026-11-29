package com.example.ticket.ticket;

/** 工单状态常量：报告表2-5 规定只有“新建／处理中／已关闭”三种。 */
public final class TicketStatus {

    public static final String NEW = "新建";
    public static final String PROCESSING = "处理中";
    public static final String CLOSED = "已关闭";

    private TicketStatus() {
    }
}
