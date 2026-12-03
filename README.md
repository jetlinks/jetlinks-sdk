# JetLinks sdk

服务端SDK包,用于统一定义JetLinks服务端开发时需要访问平台的一些通用功能API,
如设备管理,消息通知等功能.

## 文件业务归属与分离删除

上传命令及预上传请求平铺提供可选 `bizType`、`bizId` 和 `fileOptions`（文件服务选项名称数组）。业务归属用于管理分类，不授予业务访问权限。`FileSaveOptions` 仅用于本地 Reactor Context，不作为命令或请求的嵌套成员，也不参与命令载荷序列化。

- `UploadFileCommand`、`StreamUploadFileCommand` 使用 `withBizType(...)`、`withBizId(...)`、`withFileOptions("policyCleanup", ...)` 为新文件传递平铺参数。
- `PrepareUploadRequest` 使用 `setBizType(...)`、`setBizId(...)`、`setFileOptions(String[])`，经 `PrepareUploadCommand.withRequest(...)` 传递预存参数；后续指定文件 ID 上传时沿用预存归属和选项，不通过续传修改。
- `GetDeviceSnapFileCommand`、`GetStreamSnapFileCommand` 不携带文件业务归属或保存选项；本地调用可在执行命令的响应式链上通过 `contextWrite(FileSaveContext.withOptions(...))` 传递，不改变 `expire` 的截图缓存语义。
- 文件服务支持选项 `policyCleanup`，表示允许策略选择清理，本身不触发删除。

`FileInfo` 返回可空的 `bizType`、`bizId` 和 `fileDeletedTime`。时间非空表示内容已确认删除且元数据仍可保留。`DeleteFileCommand` 的平铺参数 `deleteInfo` 默认 `true`，在内容删除成功后同时移除元数据，失败保留元数据；调用 `withDeleteInfo(false)` 时仅删除内容并记录该时间，保留元数据。既有 `DeleteById` 命令继续完整删除内容和元数据。

FileInfo 和 PrepareUploadRequest 统一写入 v2 Externalizable 布局，以 NUL 开头的专用字符串区分版本；新 reader 仍可读取旧布局，嵌套对象不依赖 EOF 猜测扩展。即使新增字段全部为空也写入 v2，旧 reader 无法读取；使用这两个类型传输或持久化的提供方、消费方须配套升级 SDK。

实现与验证入口见 [组件 FileManager 契约](../jetlinks-components/README.md#filemanager-业务归属与策略清理扩展)。本次仅完成源码静态核对和 diff 检查，未执行 Java 编译或测试；开发者需先安装本仓库 API 制品，再编译 components、media 和 tenant 消费者。
