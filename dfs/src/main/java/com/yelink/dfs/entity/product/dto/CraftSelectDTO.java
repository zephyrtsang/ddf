package com.yelink.dfs.entity.product.dto;

import com.asyncexcel.core.exporter.DataExportParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CraftSelectDTO extends DataExportParam<CraftSelectDTO> {

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    private List<Integer> craftIds;
    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号")
    private String code;
    @Schema(description = "原始工艺编号")
    private String originCode;
    @Schema(description = "多个原始工艺编号，用逗号隔开")
    private String originCodes;
    /**
     * 工艺名称
     */
    @Schema(description = "工艺名称")
    private String name;
    @Schema(description = "原始工艺名称")
    private String originName;

    @Schema(description = "工艺状态")
    private String state;

    @Schema(description = "生产状态")
    private String productionState;

    @Schema(description = "批准人")
    private String approver;

    @Schema(description = "物料id")
    private Integer materialId;

    @Schema(description = "版本")
    private String version;

    @Schema(description = "排序字段 默认创建时间排序，createTime--创建时间，updateTime--更新时间")
    private String sortField;

    @Schema(description = "有无工艺参数")
    private Boolean haveProcessParameter;

    @Schema(description = "是否顺序排序 true/false")
    private Boolean isAsc;

    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    private Boolean isTemplate;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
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
    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

    /**
     * 工艺类型：正常normal 返工rework
     */
    private String type;
}
