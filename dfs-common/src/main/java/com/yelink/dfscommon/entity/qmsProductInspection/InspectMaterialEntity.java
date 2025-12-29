package com.yelink.dfscommon.entity.qmsProductInspection;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * @Description: 检验单分录明细
 * @Author: shuang
 * @Date: 2024/5/28
 * @Version:
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("qms_inspect_material")
public class InspectMaterialEntity extends Model<InspectMaterialEntity> {


    /**
     * 检验单分录明细表id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 行号
     */
    private Integer lineNumber;

    /**
     * 检验单id
     */
    private Integer inspectId;

    /**
     * 检验单编号
     */
    private String inspectCode;

    /**
     * DocumentTypeEnum
     * 关联单据类型
     */
    private String documentType;

    @TableField(exist = false)
    private String documentTypeName;

    /**
     * 关联单据的物料行id
     */
    private Integer relateRowId;
    /**
     * 关联单据物料行行号
     */
    private Integer relateRowLineNum;

    /**
     * 关联单号
     */
    private String relateDocumentCode;

    /**
     * 关联批次号
     */
    private String relateBarCode;

    /**
     * 批次类型：工单、生产订单、采购批次等
     */
    private String relateBatchType;

    @TableField(exist = false)
    private String relateBatchTypeName;

    /**
     * 物料code
     */
    private String materialCode;

    /**
     * 图号
     */
    private String drawingNumber;

    /**
     * skuId
     */
    private Integer skuId;

    /**
     * 检验方案id
     */
    private Integer schemeId;

    /**
     * 检验方案
     */
    private String schemeCode;

    @TableField(exist = false)
    private String schemeName;

    /**
     * 原单数量
     */
    private Double originalQuantity;

    /**
     * 送检数量
     */
    private Double inspectQuantity;

    /**
     * 抽样数量
     */
    private Double samplingQuantity;

    /**
     * 单位1
     */
    private String comp;

    /**
     * 单位2
     */
    private String unit;

    /**
     * 供应商编号
     */
    private String supplierCode;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 客户编号
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 关联抽样方案id
     */
    private Integer samplePlanId;

    @TableField(exist = false)
    private String samplePlanName;

    /**
     * 检验水平
     */
    private String inspectLevel;

    @TableField(exist = false)
    private String inspectLevelName;

    /**
     * 严宽度
     */
    private Integer stringency;

    @TableField(exist = false)
    private String stringencyName;

    /**
     * AQL值
     */
    private String aqlValue;

    /**
     * QualifiedEnum
     * 检验结果,1合格、0不合格
     */
    private Integer checkResult;
    @TableField(exist = false)
    private String checkResultName;

    /**
     * 检验结果,合格数量
     */
    private Double qualifiedQuantity;

    /**
     * 检验结果,不合格数量
     */
    private Double unqualifiedQuantity;

    /**
     * 检验结果,耗用时间
     */
    private Double checkConsumerTime;

    /**
     * 检验结果,时间单位
     */
    private String checkTimeUnit;

    /**
     * 产生检验结果时的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime checkResultTime;

    /**
     * 检验人
     */
    private String checkBy;

    @TableField(exist = false)
    private String checkByName;

    /**
     * QualifiedEnum
     * 复核结果,1合格、0不合格
     */
    private Integer reviewResult;
    @TableField(exist = false)
    private String reviewResultName;

    /**
     * 复核结果,合格数量
     */
    private Double reviewQualifiedQuantity;

    /**
     * 复核结果,不合格数量
     */
    private Double reviewUnqualifiedQuantity;

    /**
     * 复核结果,耗用时间
     */
    private Double reviewConsumerTime;

    /**
     * 复核结果,时间单位
     */
    private String reviewTimeUnit;

    /**
     * 产生复核结果时的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime reviewResultTime;

    /**
     * 复核人
     */
    private String reviewBy;

    @TableField(exist = false)
    private String reviewByName;

    /**
     * QualifiedEnum
     * 核准结果,1合格、0不合格
     */
    private Integer authorizeResult;
    @TableField(exist = false)
    private String authorizeResultName;

    /**
     * 核准结果,合格数量
     */
    private Double authorizeQualifiedQuantity;

    /**
     * 核准结果,不合格数量
     */
    private Double authorizeUnqualifiedQuantity;

    /**
     * 核准结果,耗用时间
     */
    private Double authorizeConsumerTime;

    /**
     * 核准结果,时间单位
     */
    private String authorizeTimeUnit;

    /**
     * 产生核准结果时的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime authorizeResultTime;

    /**
     * 核准人
     */
    private String authorizeBy;

    @TableField(exist = false)
    private String authorizeByName;

    /**
     * 最终结果（综合结果）
     */
    private String lastResult;

    /**
     * 送检时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime inspectTime;

    /**
     * 检验完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime inspectEndTime;

    /**
     * 检验开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime inspectBeginTime;

    /**
     * 送检人
     */
    private String inspectPerson;

    /**
     * 工艺ID
     */
    private Integer craftId;

    /**
     * 工序ID
     */
    private Integer processProcedureId;

    /**
     * 工序名称
     */
    private String processProcedureName;

    /**
     * 当前检验状态
     */
    private String currentStatus;
    private String currentStatusName;


    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    ///**
    // * 检验决策
    // */
    //@TableField(exist = false)
    //private List<InspectMaterialDecisionEntity> materialDecisions;


}
