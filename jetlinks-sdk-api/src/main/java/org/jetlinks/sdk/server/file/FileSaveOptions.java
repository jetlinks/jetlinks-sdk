package org.jetlinks.sdk.server.file;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 仅供平台本地 Reactor Context 使用的文件保存参数。
 * 命令及请求平铺传递业务归属和选项，不以本类型作为嵌套成员或序列化载荷。
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FileSaveOptions {

    private String bizType;

    private String bizId;

    private String[] options;
}
