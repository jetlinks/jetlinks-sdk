package org.jetlinks.sdk.server.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/** 组织岗位目录项。未分配人员的岗位同样可以出现在目录中。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationPositionInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String orgId;
}
