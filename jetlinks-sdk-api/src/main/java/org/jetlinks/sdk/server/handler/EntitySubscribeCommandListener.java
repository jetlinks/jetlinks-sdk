package org.jetlinks.sdk.server.handler;

import org.hswebframework.web.event.AsyncEvent;
import org.jetlinks.core.command.CommandHandler;
import org.jetlinks.supports.official.DeviceMetadataParser;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.PayloadApplicationEvent;
import org.springframework.context.event.GenericApplicationListener;
import org.springframework.core.ResolvableType;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 同一实例作为 Spring 监听器和命令注册器。每个实体类型独立维护订阅，
 * 仍由原实体事件等待回调完成并传播失败。
 */
public final class EntitySubscribeCommandListener<T> extends EntitySubscribeCommandRegisterHandler
    implements GenericApplicationListener {

    private static final Map<Class<?>, EntitySubscribeType> EVENTS = Arrays
        .stream(EntitySubscribeType.values())
        .collect(Collectors.toUnmodifiableMap(EntitySubscribeType::getEventClass, Function.identity()));

    private final Class<T> entityType;

    public EntitySubscribeCommandListener(Class<T> entityType) {
        this.entityType = Objects.requireNonNull(entityType);
    }

    public void register(BiConsumer<String, CommandHandler<EntityEventSubscribeCommand, Flux<Object>>> support) {
        register(support, DeviceMetadataParser.withType(ResolvableType.forClass(entityType)));
    }

    @Override
    public boolean supportsEventType(ResolvableType eventType) {
        // Spring 会缓存此判断，不能依赖当前是否已有订阅。
        ResolvableType payload = eventType.as(PayloadApplicationEvent.class).getGeneric(0);
        Class<?> eventClass = payload.resolve();
        if (eventClass == null || !EVENTS.containsKey(eventClass)) {
            return false;
        }
        Class<?> entity = payload.getGeneric(0).resolve();
        return entity == null || entity == entityType;
    }

    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (event instanceof PayloadApplicationEvent<?> payload && payload.getPayload() instanceof AsyncEvent change) {
            EntitySubscribeType type = EVENTS.get(change.getClass());
            // 旧调用直接发布事件，Spring 无法从原始类型中推断实体泛型。
            if (type != null && type.entityTypeOf(change) == entityType && callbacks.containsKey(change.getClass())) {
                change.async(handle(change));
            }
        }
    }

    @Override
    public boolean supportsAsyncExecution() {
        // 必须在发布方读取 getAsync() 前将回调加入同一事件。
        return false;
    }
}
