package com.yelink.dfs.entity.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderOpenSelectExtendDTO extends WorkOrderOpenSelectDTO {

    /**
     * 是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空
     *
     * @param
     * @return
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空")
    private Boolean isShowSimpleInfo;

    /**
     * 查询关联的工艺工序列表（true则查出，false或者空则不查）
     *
     * @param
     * @return
     */
    @Schema(description = "是否查询关联的工艺工序列表（true则查出，false或者空则不查）")
    private Boolean isShowCraftProcedureInfo;

    /**
     * 是否查询用户相关信息（true则查出，false或者空则不查）
     *
     * @param
     * @return
     */
    @Schema(description = "查询用户相关信息（true则查出，false或者空则不查）")
    private Boolean isShowUserInfo;

    /**
     * 是否查询关联的包装方案信息（true则查出，false或者空则不查）
     *
     * @param
     * @return
     */
    @Schema(description = "是否查询关联的包装方案信息（true则查出，false或者空则不查）")
    private Boolean isShowPackageSchemeInfo;

    /**
     * 是否查询关联的物料全量信息（true则查出，false或者空则不查）
     *
     * @param
     * @return
     */
    @Schema(description = "是否查询关联的物料全量信息（true则查出，false或者空则不查）")
    private Boolean isShowMaterialFieldInfo;

    /**
     * 是否查询关联的计划理论工时信息（true则查出，false或者空则不查）
     *
     * @param
     * @return
     */
    @Schema(description = "是否查询关联的计划理论工时信息（true则查出，false或者空则不查）,注意：需要使用到工艺信息，isShowCraftProcedureInfo字段需要为true，否则计算不准确")
    private Boolean isShowPlanTheoryHourInfo;

    /**
     * 是否数据隔离
     */
    @Schema(description = "是否数据隔离")
    private Boolean isDataIsolation;

    /**
     * 查询者用户名
     */
    @Schema(description = "查询者用户名")
    private String username;

}
