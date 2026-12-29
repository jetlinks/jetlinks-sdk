package org.jetlinks.sdk.server.file;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import lombok.SneakyThrows;
import org.jetlinks.core.command.AbstractStreamCommand;
import org.jetlinks.core.command.CommandSupport;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.NettyDataBuffer;
import org.springframework.core.io.buffer.NettyDataBufferFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import javax.annotation.Nonnull;
import java.io.InputStream;
import java.time.Duration;
import java.util.function.Consumer;

/**
 * 流式文件上传命令,用于进行文件上传.
 * 如设备上报文件内容时,通过此命令将文件上传到文件服务,然后存储文件访问地址到设备属性.
 *
 * <pre>{@code
 *
 *   Flux<ByteBuf> filePayload = ...;
 *
 *   //分片上传文件
 *   return StreamUploadFileCommand.execute(fileService,
 *         //文件内容
 *         filePayload,
 *         //设置文件名等信息
 *         command -> command.withFileName("face.jpg"))
 *       //获取最终文件访问地址
 *      .map(FileInfo::getAccessUrl);
 *
 * }</pre>
 *
 * @author zhouhao
 * @see org.jetlinks.sdk.server.SdkServices#fileService
 * @see CommandSupport
 * @see StreamUploadFileCommand
 * @see StreamUploadFileCommand#execute(CommandSupport, InputStream, int, Consumer)
 * @see StreamUploadFileCommand#execute(CommandSupport, Flux, Consumer)
 * @since 1.0
 */
public class StreamUploadFileCommand extends AbstractStreamCommand<ByteBuf, FileInfo, StreamUploadFileCommand> {

    // 保持引入上传策略前的 JDK 对象流兼容。
    private static final long serialVersionUID = 8879739080613976580L;

    // 发送端绑定等待确认的流，接收端只放行确认时的流。复制参数或替换正文不继承授权。
    private transient Flux<ByteBuf> policyStream;

    public boolean hasUploadPolicy() {
        return isFileManagedRead() || getFileExpirationTime() != null;
    }

    /** 带策略的上传须通过 execute 绑定确认流程，避免旧文件服务按普通文件读取正文。 */
    @Override
    @Nonnull
    public Flux<ByteBuf> stream() {
        Flux<ByteBuf> body = super.stream();
        if (body != policyStream && hasUploadPolicy()) {
            return Flux.error(new IllegalStateException("Use StreamUploadFileCommand.execute for uploads with a policy"));
        }
        return body;
    }

    /**
     * 获取文件名
     *
     * @return 文件名
     */
    public String getFileName() {
        return (String) readable().get("fileName");
    }

    /**
     * 设置文件名
     *
     * @param name 文件名
     * @return this
     */
    public StreamUploadFileCommand withFileName(String name) {
        return with("fileName", name);
    }


    /**
     * 获取文件id,有值时按照已预存文件信息做上传处理
     *
     * @return 文件id
     * @see PrepareUploadCommand
     */
    public String getFileId() {
        return getOrNull("id", String.class);
    }

    /**
     * 设置文件id,此时可不传其余文件基础信息
     *
     * @param id 文件id
     * @return this
     * @see PrepareUploadCommand
     */
    public StreamUploadFileCommand withFileId(String id) {
        return with("id", id);
    }

    /** 受管文件仅由业务服务授权读取，不返回访问直链。 */
    public StreamUploadFileCommand withFileManagedRead(boolean managed) {
        return with("fileManagedRead", managed);
    }

    public boolean isFileManagedRead() {
        Object value = readable().getOrDefault("fileManagedRead", false);
        if (!(value instanceof Boolean managed)) {
            throw new IllegalArgumentException("Invalid fileManagedRead");
        }
        return managed;
    }

    /** 文件到期时间，单位为 Unix 毫秒。普通和受管文件均可设置。 */
    public StreamUploadFileCommand withFileExpirationTime(long expirationTime) {
        return with("fileExpirationTime", expirationTime);
    }

    public Long getFileExpirationTime() {
        return getOrNull("fileExpirationTime", Long.class);
    }

    private ManagedFileClaimCommand uploadScope() {
        var scope = new ManagedFileClaimCommand()
            .with("fileName", getFileName())
            .with("fileManagedRead", isFileManagedRead());
        Long expiration = getFileExpirationTime();
        return expiration == null ? scope : scope.with("fileExpirationTime", expiration);
    }

    /** 仅由文件服务在核对策略后调用。未绑定到当前上传的命令上下文拒绝授权。 */
    public Mono<Boolean> claimManagedUpload() {
        Flux<ByteBuf> body = super.stream();
        return uploadScope().request(this).doOnNext(accepted -> {
            if (accepted) {
                policyStream = body;
            }
        });
    }

    /**
     * 执行文件上传
     *
     * @param cmd        文件服务支持
     * @param data       文件内容
     * @param bufferSize 缓冲区大小
     * @param consumer   文件上传配置
     * @return 文件信息
     */
    public static Mono<FileInfo> execute(CommandSupport cmd,
                                         InputStream data,
                                         int bufferSize,
                                         Consumer<StreamUploadFileCommand> consumer) {

        return Mono
            .defer(() -> execute0(cmd, data, bufferSize, consumer));
    }

    /**
     * 执行文件上传
     *
     * @param cmd      文件服务支持
     * @param body    文件内容
     * @param consumer 文件上传配置
     * @return 文件信息
     */
    public static Mono<FileInfo> execute(CommandSupport cmd,
                                         Flux<ByteBuf> body,
                                         Consumer<StreamUploadFileCommand> consumer) {
        StreamUploadFileCommand command = new StreamUploadFileCommand();
        consumer.accept(command);
        if (command.hasUploadPolicy()) {
            boolean managed = command.isFileManagedRead();
            return Mono.defer(() -> {
                var upload = new StreamUploadFileCommand().with(command.asMap());
                Sinks.One<Boolean> claimed = Sinks.one();
                var context = upload.uploadScope().bind(upload, claimed);
                // 远端可能提前订阅流。提供方确认文件策略前不发送正文，旧节点不能降级为普通上传。
                upload.policyStream = claimed.asMono()
                    .timeout(Duration.ofSeconds(10))
                    .filter(Boolean::booleanValue)
                    .switchIfEmpty(Mono.error(() -> new IllegalStateException("File upload policy was not accepted")))
                    .thenMany(body);
                upload.withStream(upload.policyStream);
                return cmd.execute(upload)
                    .single()
                    .map(file -> {
                        if (claimed.tryEmitValue(false).isSuccess() || (managed && file.getAccessUrl() != null)) {
                            throw new IllegalStateException("Invalid file upload receipt");
                        }
                        return file;
                    })
                    .contextWrite(context)
                    .doFinally(ignored -> claimed.tryEmitValue(false));
            });
        }
        command.withStream(body);
        return cmd
            .execute(command)
            .take(1)
            .singleOrEmpty();
    }

    @SneakyThrows
    @SuppressWarnings("all")
    private static Mono<FileInfo> execute0(CommandSupport cmd,
                                           InputStream data,
                                           int bufferSize,
                                           Consumer<StreamUploadFileCommand> consumer) {

        return execute(cmd,
                       DataBufferUtils
                           .readInputStream(() -> data,
                                            new NettyDataBufferFactory(ByteBufAllocator.DEFAULT),
                                            bufferSize)
                           .subscribeOn(Schedulers.boundedElastic())
                           .map(buffer -> ((NettyDataBuffer) buffer).getNativeBuffer()),
                       consumer);
    }


}