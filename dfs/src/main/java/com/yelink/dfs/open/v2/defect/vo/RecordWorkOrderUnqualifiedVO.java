package com.yelink.dfs.open.v2.defect.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.defect.DealEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RecordWorkOrderUnqualifiedVO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    @TableField(value = "work_order_name")
    private String workOrderName;

    /**
     * 物料code
     */
    @Schema(description = "物料code")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 工位号
     */
    @Schema(description = "工位号")
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(value = "fname")
    private String fname;

    /**
     * 序列号id
     */
    @Schema(description = "序列号id")
    @TableField(value = "sequence_id")
    private String sequenceId;

    /**
     * 记录号
     */
    @Schema(description = "记录号")
    @TableField(value = "serial_number")
    private String serialNumber;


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
     * 状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）
     */
    @Schema(description = "状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）
     */
    @Schema(description = "状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）")
    @TableField(exist = false)
    private String stateName;

    public String getStateName() {
        return Optional.ofNullable(state).map(DealEnum::getNameByCode).orElse(null);
    }

    /**
     * 不良类型
     */
    @Schema(description = "不良类型")
    @TableField(value = "defect_type")
    private String defectType;


    /**
     * 不合格原因名字
     */
    @Schema(description = "不合格原因名字")
    @TableField(value = "abnormal_name")
    private String abnormalName;

    /**
     * 备注说明
     */
    @Schema(description = "备注说明")
    @TableField(value = "remark")
    private String remark;

    /**
     * 记录时间
     */
    @Schema(description = "记录时间")
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * CreateBy
     */
    @Schema(description = "CreateBy")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 维修ID(多个以逗号隔开)
     */
    @Schema(description = "维修ID(多个以逗号隔开)")
    @TableField(value = "maintain_ids")
    private String maintainIds;

    /**
     * CreateDate
     */
    @Schema(description = "CreateDate")
    @TableField(value = "create_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(exist = false)
    private String materialName;

    /**
     * 不良类型
     */
    @Schema(description = "不良类型")
    @TableField(exist = false)
    private String defectTypeName;

    /**
     * CreateBy
     */
    @Schema(description = "CreateBy")
    @TableField(exist = false)
    private String createByName;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    @TableField(exist = false)
    private List<String> picUrls;

    /**
     * 扫码记录id
     */
    @Schema(description = "扫码记录id")
    @TableField(value = "code_record_id")
    private Integer codeRecordId;

    @Schema(hidden = true)
    @TableField(exist = false)
    private Integer workOrderId;
    /**
     * 订单号，用逗号隔开
     */
    @Schema(description = "订单号，用逗号隔开")
    @TableField(exist = false)
    private String productOrderNumber;

    /**
     * 销售订单号，用逗号隔开
     */
    @Schema(description = "销售订单号，用逗号隔开")
    @TableField(exist = false)
    private String saleOrderNumber;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    @TableField(exist = false)
    private String factoryModel;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @TableField(exist = false)
    private String materialStandard;

    /**
     * 关联资源名称
     */
    @Schema(description = "关联资源名称")
    @TableField(value = "relevance_resource_name")
    private String relevanceResourceName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @TableField(value = "production_basic_unit_name")
    private String productionBaseUnitName;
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

    @Schema(description = "工作中心id")
    @TableField(exist = false)
    private Integer workCenterId;

    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String procedureName;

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

}
