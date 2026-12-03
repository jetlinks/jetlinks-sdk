package org.jetlinks.sdk.server.file;

import com.google.common.collect.Lists;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jetlinks.core.command.CommandUtils;
import org.jetlinks.core.metadata.FunctionMetadata;
import org.jetlinks.core.metadata.SimpleFunctionMetadata;
import org.jetlinks.core.metadata.SimplePropertyMetadata;
import org.jetlinks.core.metadata.types.ArrayType;
import org.jetlinks.core.metadata.types.BooleanType;
import org.jetlinks.core.metadata.types.StringType;
import org.jetlinks.sdk.server.commons.cmd.OperationByIdCommand;
import reactor.core.publisher.Mono;

/**
 * 默认在托管文件内容删除成功后移除元数据，内容删除失败时保留元数据。
 * deleteInfo=false 时仅删除内容并记录 fileDeletedTime，保留元数据；重复调用不修改首次成功时间。
 * 原 DeleteById 命令继续完整删除文件内容及元数据。
 */
@Schema(title = "删除文件")
public class DeleteFileCommand extends OperationByIdCommand<Mono<Void>, DeleteFileCommand> {

    @Schema(description = "是否在文件内容删除成功后同时删除文件信息", defaultValue = "true")
    public boolean isDeleteInfo() {
        return !Boolean.FALSE.equals(getOrNull("deleteInfo", Boolean.class));
    }

    public DeleteFileCommand withDeleteInfo(boolean deleteInfo) {
        return with("deleteInfo", deleteInfo);
    }

    public static FunctionMetadata metadata() {
        SimpleFunctionMetadata metadata = new SimpleFunctionMetadata();
        metadata.setId(CommandUtils.getCommandIdByType(DeleteFileCommand.class));
        metadata.setName("删除文件");
        metadata.setInputs(Lists.newArrayList(
            SimplePropertyMetadata.of("id", "Id", new ArrayType().elementType(StringType.GLOBAL)),
            SimplePropertyMetadata.of("deleteInfo", "同时删除文件信息", BooleanType.GLOBAL)
        ));
        return metadata;
    }


}
