package com.yelink.dfscommon.entity.qms;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Description 检验方案
 * @Date 2021-12-15 16:44
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QualityInspectionSchemeEntity implements Serializable {


    protected static final long serialVersionUID = 1L;
    /**
     * 检验方案id
     */
    @Schema(description = "检验方案id")
    private Integer qualityInspectionSchemeId;

    /**
     * 检验方案名称
     */
    @Schema(description = "检验方案名称")
    private String qualityInspectionSchemeName;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 检测类型：来料检验、首件检验、末件检验、过程检验、库存检验、退货检验、发货检验
     */
    @Schema(description = "检测类型")
    private Integer type;
    /**
     * 检测类型
     */
    @Schema(description = "检测类型")
    private String typeName;
    /**
     * AQL值
     */
    @Schema(description = "AQL值")
    private String acceptanceQualityLimit;
    /**
     * 检查水平:1级、2级、3级、S-1、S-2、S-3、S-4、S-5
     */
    @Schema(description = "检查水平")
    private String inspectionLevel;
    /**
     * 检查水平
     */
    @Schema(description = "检查水平")
    private String inspectionLevelName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
    /**
     * 执行标准
     */
    @Schema(description = "执行标准")
    private String executiveStandard;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateByName;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String stateName;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @LogTag(name = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @LogTag(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 项目组
     */
    @Schema(description = "项目组")
    private Page<InspectionItemGroupItemEntity> page;

    /**
     * 项目组id
     */
    @Schema(description = "项目组id")
    @TableField(exist = false)
    private String inspectionItemGroupId;

    /**
     * 检验项目列表
     */
    @Schema(description = "检验项目列表")
    private List<InspectionItemEntity> inspectionItemEntityList;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 内部报告体系编码
     */
    @Schema(description = "内部报告体系编码")
    private String internalReportingSystemCode;

    /**
     * 检测方案Id集合
     */
    @Schema(description = "检测方案Id集合")
    private List<Integer> qualityInspectionSchemeIds;

}
