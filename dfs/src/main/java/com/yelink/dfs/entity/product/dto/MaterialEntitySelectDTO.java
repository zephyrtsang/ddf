package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.entity.dfs.MaterialSortDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用来代替 MaterialEntity 的物料查询条件
 * 意义:有的参数需要多选查询, 直接 MaterialEntity 接收参数存在问题
 *
 * @author sunwu
 * @Date 2022/8/16 9:47
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaterialEntitySelectDTO extends MaterialSortDTO {

    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建开始时间 yyyy-MM-dd HH:mm:ss")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建结束时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新开始时间 yyyy-MM-dd HH:mm:ss")
    private String updateStartTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新结束时间 yyyy-MM-dd HH:mm:ss")
    private String updateEndTime;

    /**
     * 编码 (多个逗号分割)
     */
    @Schema(description = "编码 (多个逗号分割)")
    private String codes;

    /**
     * 编码集合（避免物料编码中带逗号情况）
     */
    @Schema(description = "编码")
    protected List<String> codeList;

    @Schema(description = "物料特征参数ID")
    private Integer skuId;

    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id")
    private Integer ruleId;

    @Schema(description = "是否已打印")
    private Boolean isPrint;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）(多个逗号分割)
     * int -> string
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）(多个逗号分割) int -> string")
    protected String states;

    /**
     * 物料类型 (多选,多个逗号分割)
     * int -> string
     */
    @Schema(description = "物料类型 (多选,多个逗号分割) int -> string")
    protected String types;

    /**
     * 物料类型名称 (多选,多个逗号分割)
     */
    @Schema(description = "物料类型名称 (多选,多个逗号分割) ")
    protected String typeNames;

    /**
     * 分类（采购品-purchase  生产品-product）(多个逗号分割)
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）(多个逗号分割)")
    protected String sorts;

    /**
     * 名称 (多个逗号分割)
     */
    @Schema(description = "名称 (多个逗号分割)")
    protected String names;

    /**
     * 排除的物料主键ID (多个逗号分割)
     */
    @Schema(description = "排除的物料主键ID (多个逗号分割)")
    protected String excludeIds;

    /**
     * 全量物料编码
     */
    @Schema(description = "全量物料编码")
    protected String fullCode;

    /**
     * 需要使用语句拼接的sql
     */
    @Schema(description = "需要使用语句拼接的sql")
    protected List<String> applyStrs;

    @Schema(description = "物料ID")
    protected Integer id;

    @Schema(description = "物料类型")
    protected Integer type;

    @Schema(description = "物料类型名称")
    protected String typeName;

    @Schema(description = "分类（采购品-purchase  生产品-product）")
    protected String sort;


    @Schema(description = "是否按批次管理(1-是  0-否)")
    protected Boolean isBatchMag;

    @Schema(description = "是否生产流水码管理")
    protected Boolean isSupportCodeManage;


    @Schema(description = "审批状态")
    protected Integer approvalStatus;

    @Schema(description = "审核人")
    protected String approver;


    @Schema(description = "单位2")
    protected String unit;

    @Schema(description = "创建人")
    protected String createBy;

    @Schema(description = "物料单据id")
    private List<Integer> materialIds;

    @Schema(description = "是否全选打印（不填/false，则为否，true则为是）")
    private Boolean isSelectAllPrint;

    @Schema(description = "是否预览")
    private Boolean isPreview;

    @Schema(description = "是否工装物料")
    private Boolean isProcessAssembly;

    @Schema(description = "是否上传附件")
    private Boolean uploadFile;

    /**
     * 是否启用序列号管理
     */
    @Schema(description = "是否启用序列号管理")
    private Boolean isSupportSerial;

}
