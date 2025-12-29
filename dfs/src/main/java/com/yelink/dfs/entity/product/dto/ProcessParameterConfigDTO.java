package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.ProcedureDeviceTargetReferenceEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @author
 * @Description 工艺参数配置表
 * @Date 2021-12-15 19:25
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProcessParameterConfigDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 工艺id
     */
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    private Integer procedureId;

    /**
     * 设备类型id
     */
    private Integer deviceModelId;

    /**
     * 工艺参数配置列表
     */
    List<ProcedureDeviceTargetReferenceEntity> parameterConfigEntities;

    /**
     * 配方号
     */
    private String formulaNum;

    /**
     * 用量
     */
    private Integer number;
}
