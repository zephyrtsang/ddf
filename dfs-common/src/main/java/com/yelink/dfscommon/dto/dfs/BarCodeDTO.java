package com.yelink.dfscommon.dto.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.wms.StockInAndOutEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeDTO {

    /**
     * BarCodeId
     */
    private Integer barCodeId;

    /**
     * 条码号/标签号
     */
    private String barCode;

    /**
     * 条码类型（不同类型关联不同单号）
     */
    private String ruleType;

    /**
     * 条码类型名字（不同类型关联不同单号）
     */
    private String ruleTypeName;

    /**
     * 关联单号
     */
    private String relateNumber;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 数量
     */
    private Double count;

    /**
     * 条码组成信息
     */
    private String codeInfo;

    /**
     * 打印时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date printTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 供应商批号
     */
    private String supplierBatch;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 入库日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date warehousingDate;

    /**
     * 出库日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date deliveryDate;

    /**
     * 当前所在仓库名字
     */
    private String warehouseName;

    /**
     * 当前所在仓库代号
     */
    private String warehouseCode;

    /**
     * 当前库存
     */
    private Double currentInventory;

    /**
     * 出库数量
     */
    private Double outboundQuantity;

    /**
     * 入库数量
     */
    private Double receiptQuantity;

    /**
     * 单位
     */
    private String unit;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 状态名称
     */
    private String stateName;

    /**
     * 批量新增数量
     */
    private Integer num;

    /**
     * 批号规则id
     */
    private Integer numberRuleId;

    /**
     * 库位编码
     */
    private String stockLocationNum;

    /**
     * 库位名称
     */
    private String stockLocationName;

    /**
     * 是否已上架
     */
    private Boolean isStack;

    /**
     * 在库时长
     */
    private String stockDuration;

    /**
     * 查询的总数量
     */
    private Double totalQuantity;

    /**
     * 创建人名称
     */
    private String createByNickName;

    /**
     * 编码规则第二段，实际填写值（用于手动输入的情况）
     */
    private String prefixValue2;
    /**
     * 生成规则json
     */
    private String ruleDetail;

    /**
     * 自增字段
     */
    private Integer seq;

    /**
     * 出入库时批次操作的数量
     */
    private Double quantityProcessing;

    /**
     * 备注
     */
    private String remarks;


    /**
     * 来源批次
     */
    private String sourceBatch;

    /**
     * 物料规格
     */
    private String materialStandard;

    /**
     * 供应商批号
     */
    private String supplierCode;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    /**
     * 入库类型
     */
    private String inputType;

    /**
     * 关联的出入库单据对象
     */
    private StockInAndOutEntity stockInAndOutEntity;

    /**
     * 特征参数skuId
     */
    private Integer skuId;

}
