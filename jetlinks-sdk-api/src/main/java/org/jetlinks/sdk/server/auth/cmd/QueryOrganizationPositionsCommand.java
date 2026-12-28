package org.jetlinks.sdk.server.auth.cmd;

import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.sdk.server.auth.OrganizationPositionInfo;
import org.jetlinks.sdk.server.utils.CastUtils;
import reactor.core.publisher.Flux;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/**
 * 批量读取岗位目录，包含尚未分配人员的岗位。每个起点和每条结果均须具有组织读取权限。
 * 默认只查指定组织，空集合返回空。核验人员任职使用 {@link CheckOrganizationPositionEligibilityCommand}。
 */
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

    /** 仅请求向上、向下展开，不授予读取关联组织岗位的权限。 */
    public QueryOrganizationPositionsCommand withIncludeRelated(boolean includeRelated) {
        return with("includeRelated", includeRelated);
    }

    public boolean isIncludeRelated() {
        return Boolean.TRUE.equals(readable().get("includeRelated"));
    }
}
