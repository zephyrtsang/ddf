package com.yelink.dfscommon.entity.ams.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 日期树
 * @author: Chenshuainan
 * @create:
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureProcessVO {
    /**
     * 工艺工序id
     */
    private Integer craftProcedureId;
    /**
     * 工序id
     */
    private Integer procedureId;
    /**
     * 工艺工序名称
     */
    private String procedureName;

    private String procedureAlias;

    /**
     * 完成数
     */
    private Double finishSum;

    /**
     * 过站数
     */
    private Long passCount;
}
