package com.yelink.dfs.entity.product.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 工序检验项定义的查询条件
 * @date 2022/4/19 14:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectDTO {

    /**
     * 工序检验项id
     */
    private List<Integer> ids;

    /**
     * 工序检验项code
     */
    private String inspectionCode;

    /**
     * 工序检验项名称
     */
    private String inspectionName;

    /**
     * 状态（多个状态用逗号分割）
     */
    private String status;

    /**
     * 数据类型（多个状态用逗号分割）
     */
    private String dateType;

    /**
     * 检验标准
     */
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    private String inspectionInstrument;

    /**
     * 检验类型
     */
    private String inspectType;


    /**
     * 当前页
     */
    private Integer current;

    /**
     * 每页的个数
     */
    private Integer size;

    /**
     * 检验项目组编码（多个状态用逗号分割）
     */
    private String groupCodes;

}
