package com.yelink.dfs.open.v2.bom.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfs.entity.product.dto.MaterialRelateDataDTO;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * BOM详细信息VO
 * 用于搜索处理器返回完整的BOM信息，包含所有附加信息
 *
 * @author xuxinyu
 * @date 2025/10/11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomDetailVO {

    /**
     * ID
     */
    @Schema(description = "ID")
    private Integer id;

    /**
     * BOM编号
     */
    @Schema(description = "BOM编号")
    private String bomNum;

    /**
     * BOM名称
     */
    @Schema(description = "BOM名称")
    private String bomName;

    /**
     * BOM状态（1-创建 2-生效 3-停用 4-废弃）
     */
    @Schema(description = "BOM状态（1-创建 2-生效 3-停用 4-废弃）")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 生产状态
     */
    @Schema(description = "生产状态")
    private String productionState;

    /**
     * 生产状态名称
     */
    @Schema(description = "生产状态名称")
    private String productionStateName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String code;

    /**
     * ERP关联单据编号
     */
    @Schema(description = "ERP关联单据编号")
    private String erpDocumentCode;

    /**
     * BOM描述
     */
    @Schema(description = "BOM描述")
    private String bomDescribe;

    /**
     * 版本号
     */
    @Schema(description = "版本号")
    private String version;

    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    private String craftCode;

    /**
     * 工艺版本
     */
    @Schema(description = "工艺版本")
    private String craftVersion;

    /**
     * 特征参数ID
     */
    @Schema(description = "特征参数ID")
    private Integer skuId;

    /**
     * 父模板ID
     */
    @Schema(description = "父模板ID")
    private Integer parentTemplateId;

    /**
     * 是否模板
     */
    @Schema(description = "是否模板")
    private Boolean isTemplate;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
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
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;

    /**
     * 审批人姓名
     */
    @Schema(description = "审批人姓名")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人姓名
     */
    @Schema(description = "实际审批人姓名")
    private String actualApproverName;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    private String editor;

    /**
     * 编制人姓名
     */
    @Schema(description = "编制人姓名")
    private String editorName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 生效时间
     */
    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 导入时间
     */
    @Schema(description = "导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    private String createByNickname;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 更新人姓名
     */
    @Schema(description = "更新人姓名")
    private String updateByNickname;

    /**
     * 原始BOM ID
     */
    @Schema(description = "原始BOM ID")
    private Integer originId;

    /**
     * 原始BOM编号
     */
    @Schema(description = "原始BOM编号")
    private String originNum;

    /**
     * 是否停用
     */
    @Schema(description = "是否停用")
    private Boolean stopUsing;

    // ========== 扩展字段 ==========
    @Schema(description = "扩展字段1编码")
    private String bomExtendOne;

    @Schema(description = "扩展字段2编码")
    private String bomExtendTwo;

    @Schema(description = "扩展字段3编码")
    private String bomExtendThree;

    @Schema(description = "扩展字段4编码")
    private String bomExtendFour;

    @Schema(description = "扩展字段5编码")
    private String bomExtendFive;

    @Schema(description = "扩展字段6编码")
    private String bomExtendSix;

    @Schema(description = "扩展字段7编码")
    private String bomExtendSeven;

    @Schema(description = "扩展字段8编码")
    private String bomExtendEight;

    @Schema(description = "扩展字段9编码")
    private String bomExtendNine;

    @Schema(description = "扩展字段10编码")
    private String bomExtendTen;

    @Schema(description = "扩展字段1名称")
    private String bomExtendOneName;

    @Schema(description = "扩展字段2名称")
    private String bomExtendTwoName;

    @Schema(description = "扩展字段3名称")
    private String bomExtendThreeName;

    @Schema(description = "扩展字段4名称")
    private String bomExtendFourName;

    @Schema(description = "扩展字段5名称")
    private String bomExtendFiveName;

    @Schema(description = "扩展字段6名称")
    private String bomExtendSixName;

    @Schema(description = "扩展字段7名称")
    private String bomExtendSevenName;

    @Schema(description = "扩展字段8名称")
    private String bomExtendEightName;

    @Schema(description = "扩展字段9名称")
    private String bomExtendNineName;

    @Schema(description = "扩展字段10名称")
    private String bomExtendTenName;

    // ========== 附加信息字段 ==========

    /**
     * 物料信息
     */
    @Schema(description = "物料信息")
    private MaterialFieldVO materialFields;

    /**
     * BOM子物料信息
     */
    @Schema(description = "BOM子物料信息")
    private List<BomRawMaterialEntity> bomRawMaterialEntities;

    /**
     * 工艺信息
     */
    @Schema(description = "工艺信息")
    private CraftEntity craft;

    /**
     * 附件信息
     */
    @Schema(description = "附件信息")
    private List<AppendixEntity> appendixEntities;

    /**
     * 特征参数信息
     */
    @Schema(description = "特征参数信息")
    private SkuEntity skuEntity;

    /**
     * 多级BOM结构
     */
    @Schema(description = "多级BOM结构")
    private List<BomDetailVO> bomEntities;

    /**
     * 替代方案信息
     */
    @Schema(description = "替代方案信息")
    private List<ReplaceSchemeEntity> replaceSchemes;

    /**
     * 物料关联数据
     */
    @Schema(description = "物料关联数据")
    private List<MaterialRelateDataDTO> materialRelateDataDTOS;
}