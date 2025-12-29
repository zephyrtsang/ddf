package com.yelink.dfs.open.v1.material.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.open.v1.common.dto.AppendixDTO;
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
public class MaterialDTO {

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @NotBlank(message = "物料编码不能为空")
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 物料类型
     */
    @NotNull(message = "物料类型id不能为空")
    @Schema(description = "物料类型id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    /**
     * 物料名称
     */
    @NotBlank(message = "物料名称不能为空")
    @Schema(description = "物料名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称")
    private String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String standard;

    /**
     * 是否为双单位 0-false 1-true
     */
    @Schema(description = "是否为双单位 true/false")
    private Boolean isDoubleUnit = false;

    /**
     * 单位
     */
    @Schema(hidden = true)
    private String comp;

    public void setComp(String comp) {
        if (StringUtils.isNotBlank(comp)) {
            this.comp = comp;
            this.unitOne = comp;
        }
    }

    public String getComp() {
        return StringUtils.isNotBlank(comp) ? this.comp : this.unitOne;
    }

    public String getUnit() {
        return StringUtils.isNotBlank(unit) ? this.unit : this.unitTwo;
    }

    @Schema(description = "单位(该单位需要在dfs中创建)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String unitOne;

    /*public void setUnitOne(String unitOne) {
        this.unitOne = unitOne;
        if (StringUtils.isBlank(this.comp)) {
            this.comp = unitOne;
        }
    }*/

    /**
     * 单位2
     */
    @Schema(hidden = true)
    private String unit;

    public void setUnit(String unit) {
        if (StringUtils.isNotBlank(unit)) {
            this.unit = unit;
            this.unitTwo = unit;
        }
    }

    /**
     * 单位2
     */
    @Schema(description = "单位2")
    private String unitTwo;

    /*public void setUnitTwo(String unitTwo) {
        this.unitTwo = unitTwo;
        if (StringUtils.isBlank(this.unit)) {
            this.unit = unitTwo;
        }
    }*/

    /**
     * 换算系数
     */
    @Schema(description = "换算系数，该字段dfs3.12版本已废弃，请使用计量系数分子、计量系数分母，此字段算法为计量系数分子/计量系数分母")
    private Double scaleFactor;

    /**
     * 版本
     */
    @Schema(description = "版本")
    private String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（purchase-采购品  product-生产品 outsourcing-委外品）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sort;

    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    private String level;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 生效时间
     */
    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 是否按批量管理(1-是  0-否)
     */
    @Schema(description = "是否按批量管理(1-是  0-否)")
    private Boolean isBatchMag;

    /**
     * 出库规则(1-顺序出库-入库日期（默认） 0-无)
     */
    @Schema(description = "出库规则(1-顺序出库-入库日期（默认） 0-无)")
    private Integer deliveryRules;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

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
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    private Boolean isAuxiliaryMaterial;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    private String extend;

    /**
     * 图号
     */
    @Schema(description = "图号")
    private String drawingNumber;

    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    private Double materialPrice;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 材质
     */
    @Schema(description = "材质")
    private String rawMaterial;

    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    private Boolean haveBom;

    /**
     * 有无工艺
     */
    @Schema(description = "有无工艺")
    @Deprecated
    private Boolean haveCraft;

    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    private Integer craftStatus;

    /**
     * 附件集合
     */
    @Schema(description = "附件集合，不传不更新，传空数组则是删除")
    private List<AppendixDTO> appendixEntities;

    /**
     * 是否生产流水码管理
     */
    @Schema(description = "是否生产流水码管理")
    private Boolean isSupportCodeManage;

    /**
     * 损耗率
     */
    @Schema(description = "损耗率")
    private Double loseRate;

    /**
     * 最小生产批量
     */
    @Schema(description = "最小生产批量")
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    private String factoryModel;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    private String editorName;

    /**
     * 特征参数
     */
    @Schema(description = "特征参数，不传不更新")
    private List<MaterialAuxiliaryAttrDTO> auxiliaryAttrEntities;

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
     * 是否启用序列号管理
     */
    @Schema(description = "是否启用序列号管理")
    private Boolean isSupportSerial;

    /**
     * 转换类型（auto-自动换算  manual-手动填写）
     */
    @Schema(description = "转换类型（auto-自动换算  manual-手动填写）")
    private String conversionType;
}
