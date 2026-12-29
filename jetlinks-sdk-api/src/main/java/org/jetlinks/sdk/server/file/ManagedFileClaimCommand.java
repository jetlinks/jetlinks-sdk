package org.jetlinks.sdk.server.file;

import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.core.command.Command;
import org.jetlinks.core.command.CommandSupport;
import org.jetlinks.core.command.context.CommandContext;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.UUID;

/** 服务端本次调用的单次授权回调，只存在于命令上下文中，不注册到命令目录。 */
public final class ManagedFileClaimCommand extends AbstractCommand<Mono<Boolean>, ManagedFileClaimCommand> {
    private static final String PREFIX = ManagedFileClaimCommand.class.getName() + ':';
    private static final String REFERENCE = "managedFileClaim";

    CommandContext bind(Command<?> command, Sinks.One<Boolean> claimed) {
        String reference = PREFIX + UUID.randomUUID();
        command.with(REFERENCE, reference);
        return CommandContext.create(reference, ManagedFileClaimCommand::new, request ->
            Mono.fromSupplier(() -> asMap().equals(request.asMap()) && claimed.tryEmitValue(true).isSuccess()));
    }

    Mono<Boolean> request(Command<?> command) {
        String reference = command.getOrNull(REFERENCE, String.class);
        if (reference == null || !reference.startsWith(PREFIX)) {
            return Mono.just(false);
        }
        return CommandSupport.current(reference)
            .flatMap(callback -> callback.execute(this))
            .defaultIfEmpty(false);
    }
}
