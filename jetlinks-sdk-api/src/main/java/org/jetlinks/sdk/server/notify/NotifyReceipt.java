package org.jetlinks.sdk.server.notify;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 单条业务回执事实。重复上报保持 eventId，时间为毫秒。
 * 接收命令使用稳定 operationId 持久幂等，与业务修改在同一事务提交。
 */
@Getter
@Setter
public class NotifyReceipt {
    public static final String EVENT_TYPE = "notify.receipt";
    public static final String EVENT_VERSION = "1";
    public static final String PARAMETER = "receipt";
    public static final String OPERATION_ID_PARAMETER = "operationId";

    /** 服务商已受理。 */
    public static final String STATE_ACCEPTED = "accepted";
    /** 服务商已发送。 */
    public static final String STATE_SENT = "sent";
    /** 服务商已确认送达。 */
    public static final String STATE_DELIVERED = "delivered";
    /** 接收方已读。 */
    public static final String STATE_READ = "read";
    /** 发送或送达失败。 */
    public static final String STATE_FAILED = "failed";
    /** 语音执行完成，不表示用户已收听。 */
    public static final String STATE_COMPLETED = "completed";
    /** 未知状态。 */
    public static final String STATE_UNKNOWN = "unknown";

    private String eventId;
    private String notifierId;
    private String receiptId;
    private String sendId;
    private String receiver;
    /** 规范化回执状态，取值为本类的 STATE_* 常量。 */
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
