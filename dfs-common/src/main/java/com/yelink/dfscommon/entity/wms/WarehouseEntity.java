package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-04-07 16:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseEntity extends Model<WarehouseEntity> {

    /**
     * 主键
     */
    private Integer warehouseId;

    /**
     * 仓库名
     */
    private String warehouseName;

    /**
     * 仓库代号
     */
    private String warehouseCode;
    /**
     * 仓库类型
     */
    private String warehouseType;
    /**
     * 仓库类型
     */
    private String warehouseTypeName;

    /**
     * 库房描述
     */
    private String warehouseDesc;

    /**
     * 库房位置
     */
    private String location;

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
     * 状态
     */
    private Integer state;

    /**
     * 状态名称
     */
    private String stateName;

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
     * 班组Ids 逗号分隔
     */
    private String teamIds;

    /**
     * 班组Name 逗号分隔
     */
    private String teamNames;

}
