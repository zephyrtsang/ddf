package com.yelink.dfs.entity.task.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


/**
 * @Description: 表单关系配置
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskPageDTO extends CommSelectPageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "任务id")
    private Integer taskId;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderCategory;

    /**
     * 单据编码
     */
    @Schema(description = "单据编码")
    private String orderNumber;

    /**
     * 物料
     */
    @Schema(description = "物料")
    private String materialCode;

    /**
     * 物料行(默认0)
     */
    @Schema(description = "物料行Id(默认0)")
    private Integer materialLineId;

    /**
     * 上游单据类型
     */
    @Schema(description = "上游单据类型")
    private String upstreamOrderCategory;

    /**
     * 上游单据
     */
    @Schema(description = "上游单据")
    private String upstreamOrderNumber;

    /**
     * 上游物料行(默认0)
     */
    @Schema(description = "上游物料行Id(默认0)")
    private Integer upstreamMaterialLineId;

    /**
     * 单据状态编码
     */
    @Schema(description = "单据状态编码")
    private String orderState;

    /**
     * 单据状态名称
     */
    @Schema(description = "单据状态名称")
    private String orderStateName;
    /**
     * 任务状态编码
     */
    @Schema(description = "任务状态编码")
    private List<String> taskStates;

    /**
     * 根单据类型
     */
    @Schema(description = "根单据类型")
    private String rootOrderCategory;

    /**
     * 根单据编号
     */
    @Schema(description = "根单据编号")
    private String rootOrderNumber;

    /**
     * 根物料行(默认0)
     */
    @Schema(description = "根物料行Id(默认0)")
    private Integer rootMaterialLineId;

    /**
     * 人员类型
     */
    @Schema(description = "人员类型")
    private List<String> userTypes;


    private FilterRelate filterRelate;

    /**
     * 角色可见的单据类型列表（内部使用，用于SQL查询优化）
     */
    @Schema(description = "角色可见的单据类型列表", hidden = true)
    private List<String> roleOrderCategories;

    /**
     * 关系过滤的任务ID列表（内部使用，用于SQL查询优化）
     */
    @Schema(description = "关系过滤的任务ID列表", hidden = true)
    private List<Integer> relationTaskIds;


    public enum FilterRelate{
        /**
         * 按角色
         */
        ROLE,
        /**
         * 按关系
         */
        RELATION,

    }
}
