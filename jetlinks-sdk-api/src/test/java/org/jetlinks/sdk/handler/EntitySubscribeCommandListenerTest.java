package org.jetlinks.sdk.handler;

import org.hswebframework.web.crud.events.*;
import org.hswebframework.web.event.DefaultAsyncEvent;
import org.jetlinks.core.command.AbstractCommandSupport;
import org.jetlinks.sdk.server.handler.EntitySubscribeCommandListener;
import org.jetlinks.sdk.server.handler.EntitySubscribeType;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.GenericApplicationContext;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EntitySubscribeCommandListenerTest {

    private static class Support extends AbstractCommandSupport {
        final EntitySubscribeCommandListener<String> listener = new EntitySubscribeCommandListener<>(String.class);

        Support() {
            listener.register(this::registerHandler);
        }
    }

    @Test
    void routesEachStageToItsOriginalCommandAndCancels() {
        var support = new Support();
        var received = new ArrayList<String>();
        var before = List.of("before");
        var after = List.of("after");
        var subscriptions = Disposables.composite();
        try (var context = new GenericApplicationContext()) {
            context.addApplicationListener(support.listener);
            context.refresh();
            // 首次发布时没有订阅，不能把这个状态缓存为不支持该事件。
            EntityEventHelper.publishCreatedEvent(this, String.class, after, context::publishEvent).block();
            for (EntitySubscribeType type : EntitySubscribeType.values()) {
                subscriptions.add(support.executeToFlux(type.getId(), Map.of())
                    .subscribe(value -> received.add(type.getId())));
            }
            List<DefaultAsyncEvent> events = List.of(
                new EntityPrepareCreateEvent<>(after, String.class),
                new EntityBeforeCreateEvent<>(after, String.class),
                new EntityCreatedEvent<>(after, String.class),
                new EntityPrepareModifyEvent<>(before, after, String.class),
                new EntityBeforeModifyEvent<>(before, after, String.class),
                new EntityModifyEvent<>(before, after, String.class),
                new EntityPrepareSaveEvent<>(after, String.class),
                new EntityBeforeSaveEvent<>(after, String.class),
                new EntitySavedEvent<>(after, String.class),
                new EntityBeforeDeleteEvent<>(after, String.class),
                new EntityDeletedEvent<>(after, String.class));
            for (var event : events) {
                EntityEventHelper.publishEvent(this, String.class, () -> event, context::publishEvent).block();
            }
            assertEquals(List.of("subscribePrepareCreateEvent", "subscribeBeforeCreateEvent", "subscribeCreateEvent",
                "subscribePrepareModifyEvent", "subscribeBeforeModifyEvent", "subscribeModifyEvent",
                "subscribePrepareSavedEEvent", "subscribeBeforeSavedEvent", "subscribeSavedEvent",
                "subscribeBeforeDeleteEvent", "subscribeDeleteEvent"), received);

            subscriptions.dispose();
            received.clear();
            EntityEventHelper.publishCreatedEvent(this, String.class, after, context::publishEvent).block();
            assertTrue(received.isEmpty());
        } finally {
            subscriptions.dispose();
        }
    }

    @Test
    void filtersOtherEntitiesForBothGenericAndLegacyPublication() {
        var support = new Support();
        try (var context = new GenericApplicationContext()) {
            context.addApplicationListener(support.listener);
            context.refresh();
            var created = new EntityCreatedEvent<>(List.of("created"), String.class);
            var other = new EntityCreatedEvent<>(List.of(1), Integer.class);
            StepVerifier.create(support.executeToFlux("subscribeCreateEvent", Map.of()))
                .then(() -> EntityEventHelper.publishCreatedEvent(this, Integer.class, List.of(1), context::publishEvent).block())
                .then(() -> other.publish(context).block())
                .then(() -> EntityEventHelper.publishModifyEvent(this, String.class, List.of("a"), List.of("b"),
                    context::publishEvent).block())
                .then(() -> created.publish(context).block())
                .expectNext(created)
                .thenCancel()
                .verify(java.time.Duration.ofSeconds(5));
        }
    }

    @Test
    void attachesCallbacksBeforePublicationReturnsAndPropagatesTheirFailure() {
        var support = new Support();
        var failure = new IllegalStateException("subscription failed");
        try (var context = new GenericApplicationContext()) {
            context.addApplicationListener(support.listener);
            context.refresh();
            assertFalse(support.listener.supportsAsyncExecution());
            Disposable registration = support.listener.addCallback0(EntityCreatedEvent.class,
                event -> Mono.deferContextual(ctx -> Mono.error(ctx.<RuntimeException>get("failure"))));
            try {
                StepVerifier.create(EntityEventHelper.publishCreatedEvent(this, String.class, List.of("a"), context::publishEvent)
                    .contextWrite(ctx -> ctx.put("failure", failure)))
                    .expectErrorMatches(error -> error == failure)
                    .verify();
            } finally {
                registration.dispose();
            }
        }
    }
}
