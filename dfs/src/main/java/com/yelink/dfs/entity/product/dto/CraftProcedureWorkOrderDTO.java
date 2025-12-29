package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 附件文件对象
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureWorkOrderDTO {
    /**
     * Id
     */
    private Integer id;

    /**
     * 工艺ID
     */
    private Integer craftId;

    /**
     * 工序ID
     */
    private Integer procedureId;

    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 上级工序ID
     */
    private String supProcedureId;

    /**
     * 上级工序名称
     */
    private String supProcedureName;

    /**
     * 是否为最后一道工序（0-否 1-是）
     */
    private String isLastProcedure;


    /**
     * 工序组(使用UUID作为组标识)
     */
    private String craftProcedureGroup;
    
    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 下级工序
     */
    private CraftProcedureWorkOrderDTO child;

  
}
