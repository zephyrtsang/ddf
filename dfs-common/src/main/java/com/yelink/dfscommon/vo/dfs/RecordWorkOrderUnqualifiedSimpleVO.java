package com.yelink.dfscommon.vo.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RecordWorkOrderUnqualifiedSimpleVO {

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录号
     */
    @Schema(description = "记录号")
    @TableField(value = "serial_number")
    private String serialNumber;

    /**
     * 不良追溯码
     */
    @Schema(description = "不良追溯码")
    @TableField("sequence_id")
    private String sequenceId;

    /**
     * 质检方案id
     */
    @Schema(description = "质检方案id")
    @TableField(value = "scheme_id")
    private Integer schemeId;

    /**
     * 不良定义id
     */
    @Schema(description = "不良定义id")
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良类型
     */
    @Schema(description = "不良类型")
    @TableField(value = "defect_type")
    private String defectType;

    /**
     * 不良名称
     */
    @Schema(description = "不良名称")
    @TableField(value = "abnormal_name")
    private String abnormalName;

    /**
     * 不良项个数
     */
    @Schema(description = "不良项个数")
    @TableField(value = "defect_count")
    private Double defectCount;

    /**
     * 备注说明
     */
    @Schema(description = "备注说明")
    @TableField(value = "remark")
    private String remark;

    /**
     * 维修ID(多个以逗号隔开)
     */
    @Schema(description = "维修ID(多个以逗号隔开)")
    @TableField(value = "maintain_ids")
    private String maintainIds;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    @TableField(value = "record_work_order_unqualified_extend_one")
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    @TableField(value = "record_work_order_unqualified_extend_two")
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    @TableField(value = "record_work_order_unqualified_extend_three")
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    @TableField(value = "record_work_order_unqualified_extend_four")
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    @TableField(value = "record_work_order_unqualified_extend_five")
    private String recordWorkOrderUnqualifiedExtendFive;

    /**
     * 不良类型名称
     */
    @Schema(description = "不良类型名称")
    @TableField(exist = false)
    private String defectTypeName;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    @TableField(exist = false)
    private List<String> picUrls;

    /**
     * 维修类型(多个以逗号隔开)
     */
    @Schema(description = "维修类型(多个以逗号隔开)")
    @TableField(exist = false)
    private String maintainTypeNames;

    /**
     * 维修代号(多个以逗号隔开)
     */
    @Schema(description = "维修代号(多个以逗号隔开)")
    @TableField(exist = false)
    private String maintainCodes;

    /**
     * 维修名称(多个以逗号隔开)
     */
    @Schema(description = "维修名称(多个以逗号隔开)")
    @TableField(exist = false)
    private String maintainNames;

    /**
     * 不良总览
     */
    @Schema(description = "不良总览")
    @TableField(exist = false)
    private RecordWorkOrderUnqualifiedSumV2VO sumEntity;
}
