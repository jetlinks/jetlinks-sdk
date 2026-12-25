# JetLinks sdk

服务端SDK包,用于统一定义JetLinks服务端开发时需要访问平台的一些通用功能API,
如设备管理,消息通知等功能.

## 实体事件订阅

为每个实体类型创建一个 `EntitySubscribeCommandListener<T>`。在命令服务中调用 `listener.register(this::registerHandler)`，再把同一个监听器实例注册为 Spring Bean。需要显式指定实体元数据时，可以继续使用 `register(support, entityDataType)`。

监听器按事件负载中的实体泛型筛选，兼容直接发布且未携带泛型的旧事件。订阅回调随原事件一起完成。创建事件使用 `subscribeCreateEvent`，修改事件使用 `subscribeModifyEvent`，后者返回含 `before` 和 `after` 的 `EntityModifyEvent`。

现有服务可以继续使用 `EntitySubscribeCommandRegisterHandler` 和 `handle(event)` 手动转发。迁移到 Spring 监听器时移除同一订阅的手动转发，以免重复通知。
