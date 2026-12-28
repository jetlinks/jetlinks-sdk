package org.jetlinks.sdk.server.auth.cmd;

import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.sdk.server.utils.CastUtils;
import reactor.core.publisher.Flux;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/** 查询已授权组织及其上下级的 ID。仅沿各起点向上或向下查找，不从上级扩展到其他分支。 */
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
