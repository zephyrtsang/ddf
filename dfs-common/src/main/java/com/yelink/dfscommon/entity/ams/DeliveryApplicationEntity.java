package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationEntity extends Model<DeliveryApplicationEntity> {


    /**
     * id
     */
    private Integer id;

    /**
     * 申请单号
     */
    private String applicationNum;

    /**
     * 订单id
     */
    private Integer saleOrderId;

    /**
     * 订单编号(销售订单)
     */
    private String saleOrderNumber;

    /**
     * 计划出货时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态
     */
    private String stateName;

    /**
     * 销售订单名称
     */
    private String saleOrderName;

    /**
     * 创建人姓名
     */
    private String createByName;

    /**
     * 更新人姓名
     */
    private String updateByName;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料")
    @TableField(exist = false)
    private List<DeliveryApplicationMaterialEntity> materialEntities;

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
     * 客户名称;新增需求,饶燕生说可以做 --2022年2月24日
     */
    private String customerName;


    /**
     * 物料
     */
    private MaterialEntity materialFields;

    /**
     * 物料数量
     */
    private Double materialNum;

}
