package com.yelink.dfscommon.entity.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class JzRoleInfoDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 其实是keyclockId，精制叫roleId
     */
    private String roleId;
    private String roleName;
    private String remark;
    private String tag;

}
