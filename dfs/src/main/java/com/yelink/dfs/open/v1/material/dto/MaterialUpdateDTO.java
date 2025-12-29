package com.yelink.dfs.open.v1.material.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 物料ID,也用于订单物料行ID
     */
    @NotNull(message = "物料ID不能为空")
    @Schema(description = "物料ID")
    protected Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @NotNull(message = "物料装不能为空")
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    protected Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @NotBlank(message = "物料编码不能为空")
    @Schema(description = "物料编码（根据生成规则生成或输入）")
    protected String code;

    /**
     * 物料类型
     */
    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    protected Integer type;

    /**
     * 物料名称
     */
    @NotBlank(message = "物料名称不能为空")
    @Schema(description = "物料名称")
    protected String name;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称")
    protected String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    protected String standard;

    /**
     * 是否为双单位 0-false 1-true
     */
    @Schema(description = "是否为双单位 0-false 1-true")
    protected Boolean isDoubleUnit = false;

    /**
     * 单位2
     */
    @Schema(hidden = true)
    protected String unit;
    /**
     * 单位2
     */
    @Schema(description = "单位2")
    private String unitTwo;

    public String getUnitTwo() {
        return unit;
    }

    public String getUnit() {
        return unitTwo;
    }

    /**
     * 换算系数
     */
    @Schema(description = "换算系数，该字段dfs3.12版本已废弃，请使用计量系数分子、计量系数分母，此字段算法为计量系数分子/计量系数分母")
    protected Double scaleFactor;
    /**
     * 单位
     */
    @Schema(hidden = true)
    protected String comp;

    public void setComp(String comp) {
        if(StringUtils.isNotBlank(comp)){
            this.comp = comp;
            this.unitOne = comp;
        }
    }

    /**
     * 单位
     */
    @Schema(description = "单位(该单位需要在dfs中创建)")
    private String unitOne;

    public void setUnit(String unit) {
        if(StringUtils.isNotBlank(unit)){
            this.unit = unit;
            this.unitTwo = unit;
        }
    }

    /**
     * 版本
     */
    @Schema(description = "版本")
    protected String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）")
    protected String sort;

    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    protected String level;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    protected String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    protected String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date createTime;

    /**
     * 附件URL
     */
    protected String fileUrl;

    /**
     * 是否按批次管理(1-是  0-否)
     */
    @Schema(description = "是否按批次管理(1-是  0-否)")
    protected Boolean isBatchMag;

    /**
     * 出库规则(1-顺序出库-入库日期（默认） 0-无)
     */
    @Schema(description = "出库规则(1-顺序出库-入库日期（默认） 0-无)")
    protected Integer deliveryRules;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    protected String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    protected String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    protected Integer approvalStatus;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    protected String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date approvalTime;
    /**
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    protected Boolean isAuxiliaryMaterial;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    protected String extend;

    /**
     * 图号
     */
    @Schema(description = "图号")
    protected String drawingNumber;
    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    protected Double materialPrice;
    /**
     * 备注
     */
    @Schema(description = "备注")
    protected String remark;
    /**
     * 材质
     */
    @Schema(description = "材质")
    protected String rawMaterial;
    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    protected Boolean haveBom;
    /**
     * 有无工艺
     */
    @Schema(description = "有无工艺")
    protected Boolean haveCraft;

    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    protected Integer craftStatus;

    /**
     * 附件集合
     */
    @Schema(description = "附件集合，覆盖更新，传null不更新，传空数组则删除")
    protected List<AppendixEntity> appendixEntities;

    /**
     * 是否生产流水码管理
     */
    @Schema(description = "是否生产流水码管理")
    protected Boolean isSupportCodeManage;

    /**
     * 损耗率
     */
    @Schema(description = "损耗率")
    protected Double loseRate;

    /**
     * 最小生产批量
     */
    @Schema(description = "最小生产批量")
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    protected String factoryModel;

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
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object customFieldOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private Object customFieldTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private Object customFieldThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private Object customFieldFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private Object customFieldFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private Object customFieldSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private Object customFieldSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private Object customFieldEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private Object customFieldNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private Object customFieldTen;
    /**
     * 扩展字段11
     */
    @Schema(description = "扩展字段11")
    private Object customFieldEleven;

    /**
     * 计量系数分子
     */
    @Schema(description = "计量系数分子")
    private Double unitNumerator = 1.0;

    /**
     * 计量系数分母
     */
    @Schema(description = "计量系数分母")
    private Double unitDenominator = 1.0;

    /**
     * 特征参数
     */
    @Schema(description = "特征参数")
    @TableField(exist = false)
    private List<MaterialAuxiliaryAttrEntity> auxiliaryAttrEntities;

}
