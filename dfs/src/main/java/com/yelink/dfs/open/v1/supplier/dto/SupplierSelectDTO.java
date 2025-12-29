package com.yelink.dfs.open.v1.supplier.dto;

import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierSelectDTO extends BaseSortPageDTO {

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String code;

    /**
     * 供应商编码(精准查询)
     */
    @Schema(description = "供应商编码(精准查询)")
    private String fullCode;

    /**
     * 多个供应商编码(精准查询)
     */
    @Schema(description = "多个供应商编码(精准查询)")
    private List<String> fullCodes;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 供应商地址
     */
    @Schema(description = "供应商地址")
    private String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004）可自定义维护
     */
    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004）")
    private String type;

    /**
     * 联系人账号
     */
    @Schema(description = "联系人账号")
    private String contacts;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss,")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新时间 yyyy-MM-dd HH:mm:ss")
    private String updateStartTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新时间 yyyy-MM-dd HH:mm:ss")
    private String updateEndTime;

    @Schema(description = "扩展字段1")
    private String supplierExtendFieldOne;

    @Schema(description = "扩展字段2")
    private String supplierExtendFieldTwo;

    @Schema(description = "扩展字段3")
    private String supplierExtendFieldThree;

    @Schema(description = "扩展字段4")
    private String supplierExtendFieldFour;

    @Schema(description = "扩展字段5")
    private String supplierExtendFieldFive;

    @Schema(description = "扩展字段6")
    private String supplierExtendFieldSix;

    @Schema(description = "扩展字段7")
    private String supplierExtendFieldSeven;

    @Schema(description = "扩展字段8")
    private String supplierExtendFieldEight;

    @Schema(description = "扩展字段9")
    private String supplierExtendFieldNine;

    @Schema(description = "扩展字段10")
    private String supplierExtendFieldTen;

    @Schema(description = "供应类别")
    private SupplierCategoryEnum category;
}
