package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-生产工单派工配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderAssignmentConfigDTO implements Serializable {

    /**
     * 派工状态
     */
    private String assignmentState;

    /**
     * 派工时基本生产单元是否必填（是、否）
     */
    private Boolean basicProdUnitIsRequired;

}
