package org.jetlinks.sdk.server.auth.cmd;

import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.sdk.server.auth.OrganizationPositionInfo;
import org.jetlinks.sdk.server.utils.CastUtils;
import reactor.core.publisher.Flux;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/** 按授权组织批量查询岗位，默认只查询指定组织。 */
public class QueryOrganizationPositionsCommand
    extends AbstractCommand<Flux<OrganizationPositionInfo>, QueryOrganizationPositionsCommand> {

    @Serial
    private static final long serialVersionUID = 1L;

    public QueryOrganizationPositionsCommand withOrganizationIds(Collection<String> ids) {
        return with("organizationIds", List.copyOf(ids));
    }

    public Collection<String> getOrganizationIds() {
        return CastUtils.castCollection(readable().get("organizationIds"));
    }

    /** 请求包含起点的上下级岗位，范围由服务端重新校验。 */
    public QueryOrganizationPositionsCommand withIncludeRelated(boolean includeRelated) {
        return with("includeRelated", includeRelated);
    }

    public boolean isIncludeRelated() {
        return Boolean.TRUE.equals(readable().get("includeRelated"));
    }
}
