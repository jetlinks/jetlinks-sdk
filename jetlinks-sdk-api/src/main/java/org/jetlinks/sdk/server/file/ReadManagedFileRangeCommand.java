package org.jetlinks.sdk.server.file;

import io.netty.buffer.ByteBuf;
import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.core.command.CommandSupport;
import org.jetlinks.sdk.server.utils.ConverterUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

/** 受管文件字节范围读取。业务服务须先授权，再通过 executeAuthorized 交付该范围。 */
public final class ReadManagedFileRangeCommand extends AbstractCommand<Flux<ByteBuf>, ReadManagedFileRangeCommand> {

    public static ReadManagedFileRangeCommand create(String fileId, long position, long length) {
        return new ReadManagedFileRangeCommand()
            .with("fileId", fileId)
            .with("position", position)
            .with("length", length);
    }

    public String getFileId() {
        return (String) readable().get("fileId");
    }

    public long getPosition() {
        return requiredLong("position");
    }

    public long getLength() {
        return requiredLong("length");
    }

    private long requiredLong(String key) {
        Long value = getOrNull(key, Long.class);
        if (value == null) {
            throw new IllegalArgumentException("Missing file range " + key);
        }
        return value;
    }

    private ManagedFileClaimCommand readScope() {
        return new ManagedFileClaimCommand()
            .with("fileId", getFileId())
            .with("position", getPosition())
            .with("length", getLength());
    }

    /** 将本次授权限定在指定文件和字节范围。接收方负责释放收到的每个 ByteBuf。 */
    public Flux<ByteBuf> executeAuthorized(CommandSupport service) {
        var scope = readScope();
        return Flux.defer(() -> {
            var command = new ReadManagedFileRangeCommand().with(scope.asMap());
            Sinks.One<Boolean> claimed = Sinks.one();
            var context = scope.bind(command, claimed);
            return service.execute(command)
                .contextWrite(context)
                .doFinally(ignored -> claimed.tryEmitValue(false));
        });
    }

    /** 仅由文件服务调用，直接构造命令或重放已使用的授权均会失败。 */
    public Mono<Boolean> claimManagedRead() {
        return readScope().request(this);
    }

    @Override
    public Object createResponseData(Object value) {
        return ConverterUtils.convertNettyBuffer(value);
    }
}
