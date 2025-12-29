package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.constant.dfs.config.OperationObjectConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-列表配置
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class JurisdictionConfigDTO implements Serializable {
    ///**
    // * {@link OperationObjectConstant}
    // * 台账权限，批次权限，出入库单所权限
    // */
    //private String orderType;

    /**
     * {@link OperationObjectConstant}
     * 台账权限，批次权限，出入库单所权限
     */
    private String orderType;

    /**
     * 标识仓库权限
     */
    private Boolean warehousePermission;


}
