package com.yelink.dfs.entity.user.dto;

import com.yelink.dfs.entity.user.SysRoleProductionBasicUnitEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 权限产线绑定DTO
 *
 * @author Chensn
 * @Date 2021-05-18 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BindPermissionDTO {
    /**
     * 权限id 逗号分割
     */
    String permissionIds;
    /**
     * 产线id 逗号分割
     */
    String lineIds;

    /**
     * 工作中心是否全选
     */
    Boolean allWorkCenter;

    /**
     * 生产基本单元隔离列表
     */
    List<SysRoleProductionBasicUnitEntity> list;
}
