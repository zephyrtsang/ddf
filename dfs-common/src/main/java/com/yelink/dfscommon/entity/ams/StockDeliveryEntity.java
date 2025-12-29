package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 发货单
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockDeliveryEntity extends Model<StockDeliveryEntity> {

    /**
     * 主键
     */
    private Integer deliveryId;

    /**
     * 发货单号
     */
    private String sendNumber;

    /**
     * 关联出库单
     */
    private String outputOrder;

    /**
     * 客户姓名
     */
    private String customerName;

    /**
     * 客户地址
     */
    private String customerAddress;

    /**
     * 客户联系方式
     */
    private String customerPhone;

    /**
     * 发货人
     */
    private String sender;

    /**
     * 发货人电话
     */
    private String senderPhone;

    /**
     * 发货人地址
     */
    private String senderAddress;

    /**
     * 发货单状态
     */
    private Integer state;

    /**
     * 备注
     */
    private String remark;

    /**
     * 计划发货时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planTime;

    /**
     * 实际发货时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 发货单创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 物料明细
     */
    private List<StockDeliveryMaterialEntity> materialEntities;

    /**
     * 发货单状态名称
     */
    private String stateName;

    /**
     * 发货人姓名
     */
    private String senderName;

    /**
     * 销售订单
     */
    private SaleOrderEntity saleOrder;

    /**
     * 审核人
     */
    private String approver;

    /**
     * 审核人名字
     */
    private String approverName;

    /**
     * 实际审批人
     */
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    private String actualApproverName;

    /**
     * 审批状态
     */
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    private String approvalStatusName;

    /**
     * 审批建议
     */
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 创建人名字
     */
    private String createName;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    /**
     * 发货数量
     */
    private Double amount;

}
