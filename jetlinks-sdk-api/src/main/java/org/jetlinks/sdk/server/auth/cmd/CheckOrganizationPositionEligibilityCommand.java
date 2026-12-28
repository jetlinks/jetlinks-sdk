package org.jetlinks.sdk.server.auth.cmd;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hswebframework.web.bean.FastBeanCopier;
import org.jetlinks.core.command.AbstractCommand;
import org.jetlinks.sdk.server.utils.ConverterUtils;
import org.jetlinks.sdk.server.utils.CastUtils;
import reactor.core.publisher.Flux;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 批量核验已知人员的候选岗位是否属于指定组织或其上下级。起点须可读，人员须在起点直接任职且可查询。
 * 只返回提交的人员与岗位配对中实际任职且范围匹配的项，不返回组织关系、岗位名称或其他任职信息。
 * 任一集合为空都返回空。核验结果不能代替业务操作授权。
 */
public class CheckOrganizationPositionEligibilityCommand
    extends AbstractCommand<Flux<CheckOrganizationPositionEligibilityCommand.Candidate>, CheckOrganizationPositionEligibilityCommand> {

    @Serial
    private static final long serialVersionUID = 1L;

    public CheckOrganizationPositionEligibilityCommand withOrganizationIds(Collection<String> ids) {
        return with("organizationIds", List.copyOf(ids));
    }

    public Collection<String> getOrganizationIds() {
        return CastUtils.castCollection(readable().get("organizationIds"));
    }

    public CheckOrganizationPositionEligibilityCommand withCandidates(Collection<Candidate> candidates) {
        return with("candidates", candidates.stream()
            .map(row -> new Candidate(row.getPersonId(), row.getPositionId())).toList());
    }

    public List<Candidate> getCandidates() {
        if (!readable().containsKey("candidates")) return List.of();
        return ConverterUtils.convertToList(readable().get("candidates"),
            value -> FastBeanCopier.copy(value, new Candidate()));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Candidate implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private String personId;
        private String positionId;
    }
}
