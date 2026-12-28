package org.jetlinks.sdk.server.auth.cmd;

import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.sdk.server.utils.CastUtils;
import reactor.core.publisher.Flux;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/**
 * 查询可浏览目录中的组织 ID。每个起点须可读，结果只包含起点及其可读上下级。
 * 不从上级扩展到其他分支，空集合返回空。返回值不代表人员岗位资格。
 */
public class QueryRelatedOrganizationsCommand
    extends AbstractCommand<Flux<String>, QueryRelatedOrganizationsCommand> {

    @Serial
    private static final long serialVersionUID = 1L;

    public QueryRelatedOrganizationsCommand withOrganizationIds(Collection<String> ids) {
        return with("organizationIds", List.copyOf(ids));
    }

    public Collection<String> getOrganizationIds() {
        return CastUtils.castCollection(readable().get("organizationIds"));
    }
}
