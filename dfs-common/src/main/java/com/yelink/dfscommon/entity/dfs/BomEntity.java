package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomEntity extends Model<BomEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 物料ID
     */
    private Integer id;

    /**
     * bom单号
     */
    private String bomNum;

    /**
     * bom名称
     */
    private String bomName;

    /**
     * bom状态（1-创建 2-生效 3-停用 4-废弃）
     */
    private Integer state;

    /**
     * 物料编码
     */
    private String code;

    /**
     * erp关联单据编号
     */
    private String erpDocumentCode;

    /**
     * 描述
     */
    private String bomDescribe;

    /**
     * 版本
     */
    private String version;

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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 是否弃用
     */
    private Integer stopUsing;

    /**
     * 子物料
     */
    private List<BomEntity> bomEntities;

    /**
     * 成品/半成品 关联的原料
     */
    private List<BomRawMaterialEntity> bomRawMaterialEntities;

    /**
     * 创建人中文名
     */
    private String createByNickname;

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
     * 导入时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    /**
     * 父模板ID
     */
    @Schema(description = "父模板ID")
    @TableField(value = "parent_template_id")
    private Integer parentTemplateId;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    @TableField(value = "is_template")
    private Boolean isTemplate;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    @TableField(value = "editor_name")
    private String editorName;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

}
