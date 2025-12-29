package com.yelink.dfs.entity.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022-04-24 09:57
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sale_order_node_configure")
public class SaleOrderNodeConfigureEntity extends Model<SaleOrderNodeConfigureEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 订单编号
     */
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    //@TableField(value = "material_name")
    //private String materialName;

    /**
     * 节点定义配置代号
     */
    @TableField(value = "node_configure_code")
    private String nodeConfigureCode;

    /**
     * 客户名称
     */
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 订单备注信息
     */
    @TableField(value = "material_remark")
    private String materialRemark;

    /**
     * 销售人真实姓名
     */
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 计划交货数量
     */
    @TableField(value = "quantity")
    private Double quantity;

    /**
     * 计划交货日期
     */
    @TableField(value = "planned_delivery_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date plannedDeliveryDate;
    /**
     * 下单日期
     */
    @TableField(value = "order_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date orderDate;

    /**
     * 实际交货数量
     */
    @TableField(value = "actual_quantity")
    private Double actualQuantity;

    /**
     * 实际交货日期
     */
    @TableField(value = "delivery_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date deliveryDate;

    /**
     * 优先级
     */
    @TableField(value = "priority")
    private String priority;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;
    /**
     * 创建人
     */
    @TableField(exist = false)
    private String createByName;


    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 审批人
     */
    @TableField(value = "approver")
    private String approver;
    /**
     * 审批人
     */
    @TableField(exist = false)
    private String approverName;

    /**
     * 审批状态(1-已审核 2-已批准 3-驳回)
     */
    @TableField(value = "approval_status")
    private Integer approvalStatus;
    /**
     * 审批状态
     */
    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 实际审批人
     */
    @TableField(value = "actual_approver")
    private String actualApprover;
    /**
     * 实际审批人签名地址
     */
    @TableField(exist = false)
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人
     */
    @TableField(exist = false)
    private String actualApproverName;
    /**
     * 状态
     */
    @TableField(value = "state")
    private Integer state;
    /**
     * 实际审批人
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 进度(取整)
     */
    @TableField(exist = false)
    private Double process;

    /**
     * 正常或延期
     */
    @TableField(exist = false)
    private String normalOrDelay;

    /**
     * 关联节点
     */
    @TableField(exist = false)
    private List<NodeDefinitionEntity> nodes;

    /**
     * 错误描述(大屏使用)
     */
    @TableField(exist = false)
    private String exceptions;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
