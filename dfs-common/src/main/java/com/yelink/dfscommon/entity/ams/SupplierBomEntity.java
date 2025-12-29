package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 来料检验清单
 * @author zhuangweiqin
 * @Date 2021-04-10 19:05
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag(bean = "supplierBomServiceImpl", method = "selectSupBomById", param = "id")
@TableName("ams_supplier_bom")
public class SupplierBomEntity extends Model<SupplierBomEntity> {



    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 来料检验清单
     */
    @Schema(description = "来料检验清单")
    @TableField(value = "bom_num")
    private String bomNum;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "name")
    @LogTag(name = "物料名称")
    private String name;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @TableField(value = "standard")
    private String standard;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "code")
    @LogTag(name = "物料编号")
    private String code;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    @TableField(value = "num")
    @LogTag(name = "数量")
    private Double num;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "comp")
    private String comp;

    /**
     * 合格类型（合格：1，不合格：0）
     */
    @Schema(description = "合格类型（合格：1，不合格：0）")
    @TableField(value = "type")
    private String type;

    /**
     * 采购单单号
     */
    @Schema(description = "采购单单号")
    @TableField(value = "purchase_code")
    @LogTag(name = "采购单号")
    private String purchaseCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(value = "supplier_name")
    private String supplierName;

    /**
     * 入库单号
     */
    @Schema(description = "入库单号")
    @TableField(exist = false)
    @LogTag(name = "入库单号")
    private ArrayList<String> inputOrder;
    /**
     * 关联的入库id
     */
    @Schema(description = "关联的入库id")
    @TableField(exist = false)
    private List<Integer> stockInAndOutIds;
    /**
     * 关联的入库单号
     */
    @Schema(description = "关联的入库单号")
    @TableField(exist = false)
    private List<String> stockInAndOutCodes;

    /**
     * 关联的入库单号
     */
    @Schema(description = "关联的入库单号")
    @TableField(exist = false)
    private List<SupBomInAndOutEntity> supBomInAndOutEntity;

    /**
     * 状态（创建1-完成2-关闭3-取消4)）
     */
    @Schema(description = "状态（创建1-完成2-关闭3-取消4)）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    @LogTag(name = "状态")
    private String stateName;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    @LogTag(name = "创建人")
    private String createByNickname;

    /**
     * 物料的合格类型名称
     */
    @Schema(description = "物料的合格类型名称")
    @TableField(exist = false)
    @LogTag(name = "合格类型")
    private String typeName;

    /**
     * 检验数量
     */
    @Schema(description = "检验数量")
    @TableField(value = "inspection_quantity")
    private Double inspectionQuantity;

    /**
     * 合格数量
     */
    @Schema(description = "合格数量")
    @TableField(value = "qualified_quantity")
    private Double qualifiedQuantity;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    @TableField(value = "unqualified_quantity")
    private Double unqualifiedQuantity;

    /**
     * 检验结果
     */
    @Schema(description = "检验结果")
    @TableField(value = "inspection_result")
    private String inspectionResult;

    /**
     * 发货单号
     */
    @Schema(description = "发货单号")
    @TableField(value = "send_number")
    private String sendNumber;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
