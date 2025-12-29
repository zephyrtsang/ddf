package com.yelink.dfs.entity.feed;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 上料记录表
 * @Date 2022/3/29 17:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_feed_record")
public class FeedRecordEntity {

    private static final long serialVersionUID = 1L;

    /**
     * feedRecordId
     */
    @Schema(description = "主键")
    @TableId(value = "feed_record_id", type = IdType.AUTO)
    private Integer feedRecordId;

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
    private Integer facId;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    private String facName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_num")
    private String workOrderNum;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 扫描码,不一定是物料编码
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    @TableField(value = "material_num")
    private Double materialNum;

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    @TableField(value = "batch_number")
    private String batchNumber;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(exist = false)
    private String supplierName;

    /**
     * 上料时间
     */
    @Schema(description = "上料时间")
    @TableField(value = "feed_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date feedTime;

    /**
     * 上料人
     */
    @Schema(description = "上料人账号")
    @TableField(value = "feed_by")
    private String feedBy;

    /**
     * 上料人
     */
    @Schema(description = "上料人姓名")
    @TableField(exist = false)
    private String feedByName;

    /**
     * 扫码记录id
     */
    @Schema(description = "扫码记录id")
    @TableField(value = "code_record_id")
    private Integer codeRecordId;

    /**
     * 关联旧记录id
     */
    @Schema(description = "关联旧记录id")
    @TableField(value = "relate_feed_record_id")
    private Integer relateFeedRecordId;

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
     * 操作类型（1-上料，2-解绑，3-替换）
     */
    @Schema(description = "操作类型（1-上料，2-解绑，3-替换）")
    @TableField(value = "operation_type")
    private Integer operationType;

    /**
     * 操作
     */
    @Schema(description = "操作")
    @TableField(exist = false)
    private String operation;

    /**
     * 库位id
     */
    @Schema(description = "库位id")
    @TableField(exist = false)
    private Integer warehouseId;

    /**
     * 库位编号
     */
    @Schema(description = "库位编号")
    @TableField(exist = false)
    private String warehouseCode;

    /**
     * 是否是废料
     */
    @Schema(description = "是否是废料")
    @TableField(exist = false)
    private Boolean isWaste;


    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 物料编码
     * 关联物料
     */
    @Schema(description = "关联物料")
    @TableField(value = "relevance_material_code")
    private String relevanceMaterialCode;

    /**
     * 工艺工序名称
     */
    @Schema(description = "工艺工序名称")
    @TableField(exist = false)
    private String craftProcedureName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 扫码记录信息
     */
    @Schema(description = "扫码记录信息")
    @TableField(exist = false)
    private ProductFlowCodeRecordEntity productFlowCodeRecordEntity;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    @TableField(exist = false)
    private String saleOrderNumber;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(exist = false)
    private String customerName;

    @Schema(description = "产品编码")
    @TableField(exist = false)
    private String productCode;

    @Schema(description = "产品名称")
    @TableField(exist = false)
    private String productName;

    @Schema(description = "生产订单编号")
    @TableField(exist = false)
    private String productOrderNumber;

    /**
     * 来源
     */
    @Schema(description = "来源")
    @TableField(value = "source")
    private String source;
}
