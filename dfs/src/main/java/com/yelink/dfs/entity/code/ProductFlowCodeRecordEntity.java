package com.yelink.dfs.entity.code;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureVO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Description 生产流水码记录表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_product_flow_code_record")
public class ProductFlowCodeRecordEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 生产流水码记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "生产流水码记录id")
    private Integer id;

    /**
     * 条码号
     */
    @Schema(description = "条码号")
    @TableField(value = "product_flow_code")
    private String productFlowCode;

    /**
     * 关联条码
     */
    @Schema(description = "关联条码")
    @TableField(exist = false)
    private String codeRelevance;


    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(value = "relation_number")
    private String relationNumber;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    @TableField(exist = false)
    private String saleOrderNumber;

    /**
     * 类型
     */
    @Schema(description = "类型")
    @TableField(value = "type")
    private Integer type;

    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    @TableField(exist = false)
    private String typeName;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(exist = false)
    private String lineName;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    @TableField(value = "fac_id")
    private Integer FacId;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    private String FacName;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(value = "produre_id")
    private Integer produreId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String produreName;

    /**
     * 工序备注
     */
    @Schema(description = "工序备注")
    @TableField(exist = false)
    private String produreRemark;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料编码（多个）")
    @TableField(exist = false)
    private String materialNames;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_time")
    private Date reportTime;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    @TableField(value = "report_by")
    private String reportBy;

    /**
     * 上报人名称
     */
    @Schema(description = "上报人名称")
    @TableField(exist = false)
    private String reportByName;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private String deviceId;

    /**
     * 上报属性
     */
    @TableField(value = "report_attribute")
    private String reportAttribute;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 老化时间
     */
    @TableField(exist = false)
    private String oldTime;

    /**
     * 老化标准时间
     */
    @TableField(exist = false)
    private String standard;


    /**
     * 排序
     */
    @TableField(exist = false)
    private Integer sort;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 是否参与报工
     */
    @TableField(value = "is_report")
    private Boolean isReport;

    /**
     * 是否计算投入数
     */
    @TableField(value = "is_input")
    private Boolean isInput;


    /**
     * 是否参与不良报工
     */
    @TableField(value = "is_unqualified")
    private Boolean isUnqualified;

    /**
     * 是否是维修
     */
    @TableField(value = "is_maintain")
    private Boolean isMaintain;

    /**
     * 是否是质检
     */
    @TableField(value = "is_quality")
    private Boolean isQuality;

    /**
     * 维修类型
     */
    @TableField(value = "maintain_type")
    private Integer maintainType;

    /**
     * 维修类型名字
     */
    @TableField(exist = false)
    private String maintainTypeName;

    /**
     * 指定返回维修工艺工序id
     */
    @TableField(value = "back_craft_procedure_id")
    private Integer backCraftProcedureId;

    /**
     * 指定返回维修工艺工序名称
     */
    @TableField(exist = false)
    private String backCraftProcedureName;

    /**
     * 是否是维修
     */
    @TableField(exist = false)
    private String isMaintainName;

    /**
     * 是否达到老化时长
     */
    @TableField(exist = false)
    private Boolean isOld;


    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;


    /**
     * 是否为关键工序
     */
    @TableField(value = "is_key_procedure")
    private Boolean isKeyProcedure;

    /**
     * 版本号
     */
    @Schema(description = "版本号")
    @TableField(value = "version")
    private Integer version;

    /**
     * 初次不良
     */
    @Schema(description = "初次不良")
    @TableField(value = "first_unqualified")
    private Boolean firstUnqualified;
    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 质量状态
     */
    @TableField(exist = false)
    private String qualityState;

    /**
     * 质量状态名称
     */
    @TableField(exist = false)
    private String qualityStateName;

    /**
     * 关联批次
     */
    @TableField(exist = false)
    private String batch;

    @Schema(description = "工作中心id")
    @TableField(exist = false)
    private Integer workCenterId;

    @Schema(description = "工作中心")
    @TableField(exist = false)
    private String workCenterName;

    @Schema(description = "工序 (多个','分隔)")
    @TableField(exist = false)
    private String procedureName;
    @TableField(exist = false)
    private String procedureAlias;

    /**
     * 上报人签名地址
     */
    @Schema(description = "上报人签名地址")
    @TableField(value = "report_signature_url")
    private String reportSignatureUrl;

    /**
     * 记录扩展信息
     */
    @Schema(description = "记录扩展信息")
    @TableField(exist = false)
    private ProductFlowCodeRecordExtendEntity codeRecordExtendEntity;

    /**
     * 指标上报记录
     */
    @Schema(description = "指标上报记录")
    @TableField(exist = false)
    private List<CodeTargetRecordEntity> codeTargetRecordList;

    /**
     * 上料记录
     */
    @Schema(description = "上料记录")
    @TableField(exist = false)
    private List<FeedRecordEntity> feedRecordEntityList;

    /**
     * 工艺工序信息
     */
    @Schema(description = "工艺工序信息")
    @TableField(exist = false)
    private CraftProcedureVO craftProcedureVO;

}
