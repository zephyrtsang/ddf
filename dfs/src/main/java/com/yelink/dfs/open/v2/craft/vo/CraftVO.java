package com.yelink.dfs.open.v2.craft.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
public class CraftVO {

    @Schema(description = "工艺id")
    private Integer craftId;

    @Schema(description = "工艺唯一标识(内部码)")
    private String craftCode;

    @Schema(description = "工艺版本号")
    private String craftVersion;

    @Schema(description = "工艺名称")
    private String name;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料明细")
    private MaterialFieldVO materialFields;

    @Schema(description = "工艺描述")
    private String craftDesc;

    @Schema(description = "工艺状态（1-创建 2-已审核 3-已批准 4-发放）")
    private Integer state;

    @Schema(description = "状态名称")
    private String stateName;

    @Schema(description = "生产状态(testProduction-试产,massProduction-量产)")
    private String productionState;

    @Schema(description = "生产状态名称")
    private String productionStateName;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "创建人中文名")
    private String createByNickname;

    @Schema(description = "更新人中文名")
    private String updateByNickname;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "审核人")
    private String approver;

    @Schema(description = "审核人名字")
    private String approverName;

    @Schema(description = "实际审批人")
    private String actualApprover;

    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    @Schema(description = "审批状态")
    private Integer approvalStatus;

    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    @Schema(description = "审批建议")
    private String approvalSuggestion;

    @Schema(description = "工序控制检查")
    private Boolean procedureControllerCheck;

    @Schema(description = "编制人")
    private String editor;

    @Schema(description = "编制人")
    private String editorName;

    @Schema(description = "是否是模板，默认否")
    private Boolean isTemplate;

    @Schema(description = "类型(normal--正常，rework--返工)")
    private String type;

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "工艺原始id")
    private Integer originId;

    @Schema(description = "工艺编号")
    private String originCode;

    @Schema(description = "工艺原始名称")
    private String originName;

    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    @Schema(description = "版本最大修订次数")
    private Integer versionRevision;

    @Schema(description = "工艺扩展字段")
    private String extend;


}
