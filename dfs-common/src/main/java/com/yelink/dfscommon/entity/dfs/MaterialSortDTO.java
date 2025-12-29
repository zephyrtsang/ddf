package com.yelink.dfscommon.entity.dfs;

import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


/**
 * 此对象可以用查询和标记排序使用
 * @author sunwu
 * @Date 2022/8/24 16:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterialSortDTO extends BaseSortPageDTO {

    // ----------------------------------以下为可排序字段--------------------------------------
    @SortField(column = "code")
    @Schema(description = "物料编码")
    private String code;

    @SortField(column = "name")
    @Schema(description = "物料名称")
    private String name;

    @SortField(column = "comp")
    @Schema(description = "单位")
    protected String comp;

    @SortField(column = "createTime")
    protected String createTime;

    @SortField(column = "updateTime")
    protected String updateTime;

    @SortField(column = "version")
    @Schema(description = "版本")
    protected String version;

    @SortField(column = "level")
    @Schema(description = "物料等级")
    protected String level;

    @SortField(column = "standard")
    @LogTag(name = "物料规格")
    protected String standard;

    @SortField(column = "loseRate")
    @Schema(description = "损耗率")
    protected Double loseRate;

    @SortField(column = "drawingNumber")
    @Schema(description = "图号")
    protected String drawingNumber;

    @SortField(column = "rawMaterial")
    @Schema(description = "材质")
    protected String rawMaterial;

    @SortField(column = "factoryModel")
    @Schema(description = "工厂型号")
    protected String factoryModel;

    @SortField(column = "remark")
    @Schema(description = "备注")
    protected String remark;

    @SortField(column = "minimumProductionLot")
    @Schema(description = "最小生产批量")
    private Double minimumProductionLot;

    @SortField(column = "materialPrice")
    @Schema(description = "该物料单价")
    protected Double materialPrice;

    @SortField(column = "nameEnglish")
    @Schema(description = "物料英文名称")
    protected String nameEnglish;

    @SortField(column = "state")
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    protected Integer state;

    @SortField(column = "isAuxiliaryMaterial")
    @Schema(description = "是否为辅料")
    protected Boolean isAuxiliaryMaterial;

    @SortField(column = "haveBom")
    @Schema(description = "有无bom")
    protected Boolean haveBom;

    @SortField(column = "haveCraft")
    @Schema(description = "有无工艺")
    protected Boolean haveCraft;

    /**
     * 扩展字段1
     */
    @SortField(column = "customFieldOne")
    @Schema(description = "扩展字段1")
    private Object customFieldOne;
    /**
     * 扩展字段2
     */
    @SortField(column = "customFieldTwo")
    @Schema(description = "扩展字段2")
    private Object customFieldTwo;
    /**
     * 扩展字段3
     */
    @SortField(column = "customFieldThree")
    @Schema(description = "扩展字段3")
    private Object customFieldThree;
    /**
     * 扩展字段4
     */
    @SortField(column = "customFieldFour")
    @Schema(description = "扩展字段4")
    private Object customFieldFour;
    /**
     * 扩展字段5
     */
    @SortField(column = "customFieldFive")
    @Schema(description = "扩展字段5")
    private Object customFieldFive;
    /**
     * 扩展字段6
     */
    @SortField(column = "customFieldSix")
    @Schema(description = "扩展字段6")
    private Object customFieldSix;
    /**
     * 扩展字段7
     */
    @SortField(column = "customFieldSeven")
    @Schema(description = "扩展字段7")
    private Object customFieldSeven;
    /**
     * 扩展字段8
     */
    @SortField(column = "customFieldEight")
    @Schema(description = "扩展字段8")
    private Object customFieldEight;
    /**
     * 扩展字段9
     */
    @SortField(column = "customFieldNine")
    @Schema(description = "扩展字段9")
    private Object customFieldNine;
    /**
     * 扩展字段10
     */
    @SortField(column = "customFieldTen")
    @Schema(description = "扩展字段10")
    private Object customFieldTen;
    /**
     * 扩展字段11
     */
    @SortField(column = "customFieldEleven")
    @Schema(description = "扩展字段11")
    private Object customFieldEleven;

    // ----------------------------------------------------------------------------------------


}
