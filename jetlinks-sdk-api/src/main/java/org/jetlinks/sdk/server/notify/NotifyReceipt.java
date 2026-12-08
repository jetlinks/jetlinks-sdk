package org.jetlinks.sdk.server.notify;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 单条业务回执事实。重复上报保持 eventId，时间为毫秒；completed 不代表语音已收听。
 * 接收命令使用稳定 operationId 持久幂等，与业务修改在同一事务提交。
 */
@Getter
@Setter
public class NotifyReceipt {
    public static final String EVENT_TYPE = "notify.receipt";
    public static final String EVENT_VERSION = "1";
    public static final String PARAMETER = "receipt";
    public static final String OPERATION_ID_PARAMETER = "operationId";

    private String eventId;
    private String notifierId;
    private String receiptId;
    private String sendId;
    private String receiver;
    /** accepted/sent/delivered/read/failed/completed/unknown，与渠道规范化状态一致。 */
    private String state;
    private Long eventTime;
    private Long receivedTime;
    private String bizType;
    private String bizId;
    private Map<String, Object> bizExt;
    private String code;
    private String message;
    private Map<String, Object> data;
}
