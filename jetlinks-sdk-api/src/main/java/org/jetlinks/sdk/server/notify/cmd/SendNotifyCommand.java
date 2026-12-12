package org.jetlinks.sdk.server.notify.cmd;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jetlinks.core.command.AbstractCommand;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Schema(title = "发送消息通知")
public class SendNotifyCommand extends AbstractCommand<Flux<NotifyResult>, SendNotifyCommand> {

    @Schema(title = "通知配置ID")
    public String getNotifierId() {
        return (String) readable().get("notifierId");
    }

    @Schema(title = "模版ID")
    public String getTemplateId() {
        return (String) readable().get("templateId");
    }

    @Schema(title = "通知模版变量")
    @SuppressWarnings("all")
    public Map<String, Object> getVariable() {
        return (Map<String, Object>) readable()
            .getOrDefault("variable", Collections.emptyMap());
    }

    @Schema(title = "业务类型")
    public String getBizType() {
        return getOrNull("bizType", String.class);
    }

    public SendNotifyCommand withBizType(String bizType) {
        return with("bizType",bizType);
    }


    @Schema(title = "业务ID")
    public String getBizId() {
        return getOrNull("bizId", String.class);
    }

    public SendNotifyCommand withBizId(String bizId) {
        return with("bizId",bizId);
    }

    @Schema(title = "业务回执命令地址", description = "可选，command://service/module/command；目标需支持持久幂等")
    public String getReceiptCallback() {
        return getOrNull("receiptCallback", String.class);
    }

    public SendNotifyCommand withReceiptCallback(String receiptCallback) {
        return with("receiptCallback", receiptCallback);
    }

    @Schema(title = "描述")
    public String getDescription() {
        return getOrNull("description", String.class);
    }

    @Schema(title = "是否开启重试", description = "默认开启,发送通知会进入队列,无法立即获取到通知结果.")
    public boolean isRetryEnabled() {
        Boolean enabled = getOrNull("retryEnabled", Boolean.class);
        return enabled == null || enabled;
    }

    public SendNotifyCommand enableRetry() {
        writable().put("retryEnabled", true);
        return castSelf();
    }

    public SendNotifyCommand disableRetry() {
        writable().put("retryEnabled", false);
        return castSelf();
    }


    @Schema(title = "业务拓展信息")
    @SuppressWarnings("all")
    public Map<String, Object> getBizExt() {
        return (Map<String, Object>) readable().getOrDefault("bizExt", Collections.emptyMap());
    }

    public SendNotifyCommand withBizExt(Map<String, Object> bizExt) {
        writable().put("bizExt", bizExt);
        return castSelf();
    }

    @SuppressWarnings("all")
    public SendNotifyCommand withBizExt(String key, Object value) {
        ((Map<String, Object>) writable()
            .computeIfAbsent("bizExt", ignore -> new HashMap<>()))
            .put(key, value);
        return castSelf();
    }

    public SendNotifyCommand withNotifierId(String notifierId) {
        writable().put("notifierId", notifierId);
        return castSelf();
    }

    public SendNotifyCommand withTemplateId(String templateId) {
        writable().put("templateId", templateId);
        return castSelf();
    }

    public SendNotifyCommand withVariable(Map<String, Object> variable) {
        writable().put("variable", variable);
        return castSelf();
    }

    @SuppressWarnings("all")
    public SendNotifyCommand withVariable(String key, Object value) {
        ((Map<String, Object>) writable()
            .computeIfAbsent("variable", ignore -> new HashMap<>()))
            .put(key, value);
        return castSelf();
    }
}
