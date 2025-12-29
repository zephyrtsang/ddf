package com.yelink.dfs.entity.code.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.vo.ProcedureRecordVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author yangyang
 * @Description 单品码表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeInfromationDTO extends Model<ProductFlowCodeInfromationDTO> {

    private static final long serialVersionUID = 1L;

    /**
     * 生产流水码id
     */
    @Schema(description = "单品码id")
    private Integer id;

    /**
     * 生产流水码
     */
    @Schema(description = "单品码")
    @TableField(value = "product_flow_code")
    private String productFlowCode;

    /**
     * 成品码
     */
    @Schema(description = "成品码")
    private String finishedProductCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 维修状态
     */
    @Schema(description = "维修状态")
    private Integer maintainState;

    /**
     * 维修状态名称
     */
    @Schema(description = "维修状态名称")
    private String maintainStateName;

    /**
     * 质检状态
     */
    @Schema(description = "质检状态")
    private Integer qualityState;

    /**
     * 质检状态名称
     */
    @Schema(description = "质检状态名称")
    private String qualityStateName;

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
    private String typeName;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relationNumber;

    /**
     * 生产订单号
     */
    @Schema(description = "生产订单号")
    private String productOrderNumber;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String createByNickName;


    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;


    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(exist = false)
    private Integer num;

    /**
     * 批号规则id
     */
    @Schema(description = "批号规则id")
    @TableField(exist = false)
    private Integer numberRuleId;


    /**
     * 生成规则json
     */
    @Schema(description = "生成规则json")
    private String ruleDetail;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 条码组成信息
     */
    @Schema(description = "条码组成信息")
    private String barCodeInfo;

    /**
     * 条码生成规则编号
     */
    @Schema(description = "条码生成规则编号")
    private String ruleCode;

    /**
     * 自增字段
     */
    @Schema(description = "自增字段")
    private Integer seq;

    /**
     * 投入时间
     */
    @Schema(description = "投入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 产出时间
     */
    @Schema(description = "产出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     * 生成采购单品码
     * relatedMap 需传 relatedMap: {"purchase": "值为具体的采购订单号"}
     */
    private Map<String, String> relatedMap;

    /**
     * 工序过站信息
     */
    @Schema(description = "工序过站信息")
    private List<ProcedureRecordVO> recordVOList;

    /**
     * 工序过站状态
     */
    @Schema(description = "工序过站状态")
    private String recordStateName;

    /**
     * 关联条码
     */
    private String codeRelevance;

    /**
     * 物料名称
     */
    private String materialNames;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * bom编号
     */
    private String bomCode;

    /**
     * Bom 版本
     */
    private String bomVersion;

    public class Delete {
    }

    public class Update {
    }
}
