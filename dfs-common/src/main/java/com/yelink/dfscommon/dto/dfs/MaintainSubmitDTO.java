package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 维修工位机提交实体
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainSubmitDTO {

    /**
     * 流水码
     */
    private String productFlowCode;

    /**
     * 流水码
     */
    private String workOrderNumber;

    /**
     * 维修类型
     */
    private Integer maintainType;

    /**
     * 指定返修工艺工序id
     */
    private Integer backCraftProcedureId;

    /**
     *  工艺工序id
     */
    private Integer craftProcedureId;

    /**
     * 工位id
     */
    private Integer fid;

    /**
     * 替换流水码
     */
    private String replaceCode;


    /**
     * 登录名
     */
    private String userName;


}

