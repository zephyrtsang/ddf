package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/9/1 19:25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftEntity {

    /**
     * 工艺id
     */
    private Integer craftId;

    /**
     * 工艺编号
     */
    private String craftCode;

    /**
     * 工艺版本号
     */
    private String craftVersion;

    /**
     * 工艺名称
     */
    private String name;

    /**
     * 物料（成品/半成品）id
     */
    private Integer materialId;

    /**
     * 生产品物料编号
     */
    private String materialCode;

    /**
     * 描述
     */
    @LogTag(name = "工艺描述")
    private String craftDesc;

    /**
     * 有效期开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date validityFrom;

    /**
     * 有效期结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date validityTo;

    /**
     * 工艺状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    private Integer state;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 审核人
     */
    private String approver;

    /**
     * 实际审批人
     */
    private String actualApprover;

    /**
     * 审批状态
     */
    private Integer approvalStatus;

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
     * 工序控制检查
     */
    private Boolean procedureControllerCheck;

}
