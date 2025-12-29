package com.yelink.dfscommon.dto.qms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * @author
 * @Description 送检单
 * @Date 2021-12-15 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InspectionSheetSelectDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 送检单id
     */
    @Schema(description = "送检单id")
    private Integer inspectionSheetId;
    /**
     * 送检单号
     */
    @Schema(description = "送检单号")
    private String inspectionSheetCode;
    /**
     * 送检单状态
     */
    @Schema(description = "送检单状态")
    private String status;

    private List<Integer> statusList;
    /**
     * 开始创建时间
     */
    @Schema(description = "创建时间")
    private String startTime;
    /**
     * 结束创建时间
     */
    @Schema(description = "创建时间")
    private String endTime;

    /**
     * 送检类型
     */
    @Schema(description = "送检类型")
    private String sheetType;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;



    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;

    /**
     * 多个工单编号
     */
    @Schema(description = "多个工单编号")
    private Set<String> workOrderNumbers;

    /**
     * 产线名称
     */
    @Schema(description = "送检单id")
    private String lineName;

    /**
     * 不良描述名称
     */
    @Schema(description = "不良描述名称")
    private String defectName;
    /**
     * 结论类型
     */
    @Schema(description = "结论类型")
    private String conclusionName;

    private List<Integer> sheetTypes;

    private List<String> materialCodes;

    private List<String> conclusions;

    private List<Integer> lineIds;
    private List<Integer> defectIds;
    private Integer current;
    private Integer size;

}
