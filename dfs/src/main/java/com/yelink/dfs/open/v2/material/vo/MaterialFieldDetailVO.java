package com.yelink.dfs.open.v2.material.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
import com.yelink.dfscommon.vo.dfs.MaterialAuxiliaryAttrVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * 绑定的物料对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MaterialFieldDetailVO {

    /**
     * 物料ID,也用于订单物料行ID
     */
    @Schema(description = "物料ID")
    protected Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    protected Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码")
    protected String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    protected Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    protected String typeName;

    /**
     * 物料名称
     */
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
    @Schema(description = "单位2")
    protected String unit;
    /**
     * 换算系数
     */
    @Schema(description = "换算系数，该字段dfs3.12版本已废弃，请使用计量系数分子、计量系数分母，此字段算法为计量系数分子/计量系数分母")
    @Deprecated
    protected Double scaleFactor;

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
     * 单位
     */
    @Schema(description = "单位")
    protected String comp;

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
     * 分类名称
     */
    @Schema(description = "分类名称")
    protected String sortName;

    public String getSortName() {
        return Optional.ofNullable(sortName).orElse(MaterialSortEnum.getNameByCode(this.sort));
    }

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
    @Schema(description = "有无工艺（废弃），请用craftStatus")
    @Deprecated
    protected Boolean haveCraft;

    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    protected Integer craftStatus;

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
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    private String editorName;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private String customFieldOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private String customFieldTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private String customFieldThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private String customFieldFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private String customFieldFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private String customFieldSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private String customFieldSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private String customFieldEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private String customFieldNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private String customFieldTen;

    /**
     * 扩展字段11
     */
    @Schema(description = "扩展字段11")
    private String customFieldEleven;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    private String packageSchemeCode;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    private Boolean isPrint;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    @FieldValueValidate
    private String qualityLevel;

    /**
     * 是否启用保质期
     */
    @Schema(description = "是否启用保质期")
    private Boolean isEnableShelfLife;

    /**
     * 保质期
     */
    @Schema(description = "保质期")
    private Double shelfLifeTime;

    /**
     * 保质期单位
     */
    @Schema(description = "保质期单位")
    private String shelfLifeUnit;

    /**
     * 储藏条件
     */
    @Schema(description = "储藏条件")
    private String storageConditions;

    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    @Schema(description = "创建人姓名")
    protected String createByNickname;

    @Schema(description = "修改人姓名")
    protected String updateByName;

    @Schema(description = "审核人名字")
    protected String approverName;

    @Schema(description = "实际审批人名字")
    protected String actualApproverName;

    @Schema(description = "实际审批人签名地址")
    private String actualApproverSignatureUrl;

    @Schema(description = "二维码信息")
    private String qrCode;

    @Schema(description = "状态名称")
    protected String stateName;

    @Schema(description = "审批状态名称")
    protected String approvalStatusName;

    @Schema(description = "工装参数")
    private MaterialProcessAssemblyVO processAssemblyEntity;

    @Schema(description = "物料属性清单")
    private List<MaterialAttributeListVO> materialAttributeListEntities;

    @Schema(description = "特征参数")
    private List<MaterialAuxiliaryAttrVO> auxiliaryAttrEntities;

    /**
     * 转换类型（auto-自动换算  manual-手动填写）
     */
    @Schema(description = "转换类型（auto-自动换算  manual-手动填写）")
    private String conversionType;

}
