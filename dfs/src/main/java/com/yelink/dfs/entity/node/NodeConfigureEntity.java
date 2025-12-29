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
 * @Date 2022-04-22 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_node_configure")
public class NodeConfigureEntity extends Model<NodeConfigureEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置代号
     */
    @TableField(value = "configure_code")
    private String configureCode;

    /**
     * 指定对象
     */
    @TableField(value = "specify_object")
    private String specifyObject;
    /**
     * 指定对象
     */
    @TableField(exist = false)
    private String specifyObjectName;

    /**
     * 销售订单号
     */
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料类型
     */
    @TableField(value = "material_type")
    private Integer materialType;
    /**
     * 物料类型
     */
    @TableField(exist = false)
    private String materialTypeName;

    /**
     * 状态 1-创建 2-生效 3-作废
     */
    @TableField(value = "state")
    private Integer state;
    /**
     * 状态
     */
    @TableField(exist = false)
    private String stateName;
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
     * 审批时间
     */
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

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
     * 审批建议
     */
    @TableField(value = "approval_suggestion")
    private String approvalSuggestion;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;
    /**
     * 新增类型 factoryConfiguration-工厂配置 customConfiguration-自定义配置
     */
    @TableField(value = "add_type")
    private String addType;
    /**
     * 新增类型
     */
    @TableField(exist = false)
    private String addTypeName;
    /**
     * 工厂配置id
     */
    @TableField(value = "pid")
    private Integer pid;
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
     * 节点顺序列表
     */
    @TableField(exist = false)
    private List<NodeSequenceEntity> nodeSequenceList;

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
