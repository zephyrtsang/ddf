package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.utils.CommonUtil;
import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yangyang
 * @Description 打印流水码的打印条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeRecordSelectDTO extends BaseLimitCountPageDTO {

    /**
     * 单品码
     */
    @Schema(description = "单品码")
    private String productFlowCode;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relationNumber;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    private String productOrderNumber;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    private String saleOrderNumber;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private ArrayList<Integer> type;


    /**
     * 制造单元id
     */
    @Schema(description = "制造单元id")
    private ArrayList<Integer> lineId;

    @Schema(description = "制造单元id(多个逗号分割)")
    private String lineIds;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private ArrayList<Integer> facId;

    @Schema(description = "工位id(多个逗号分割)")
    private String facIds;

    /**
     * 工序id
     */
    @Schema(description = "工序id")
    private Integer produreId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String produreName;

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
     * 起始id
     */
    @Schema(description = "起始id")
    private Integer startId;

    /**
     * 上报开始时间
     */
    @Schema(description = "上报开始时间")
    private String startTime;

    /**
     * 关联批次
     */
    @Schema(description = "关联批次")
    private String batch;

    /**
     * 上报结束时间
     */
    @Schema(description = "上报结束时间")
    private String endTime;

    @Schema(description = "页数")
    private Integer currentPage;

    @Schema(description = "单页大小")
    private Integer size;


    @Schema(description = "数据同步页数")
    private Integer synCurrentPage;

    @Schema(description = "数据同步单页大小")
    private Integer synSize;

    /**
     * 当前页最小的id
     */
    private Integer currentMinId;

    /**
     * 工作中心id(多个逗号分割)
     */
    @Schema(description = "工作中心id")
    private String workCenterId;

    /**
     * 工序id(多个逗号分割)
     */
    @Schema(description = "工序id(多个逗号分割)")
    private String procedureIds;

    @Schema(description = "工序id2 供别名使用(多个逗号分割)")
    private String procedureIds2;

    /**
     * 是否补报
     */
    private Boolean supplementaryReport;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    private String reportByName;

    /**
     * id列表
     */
    @Schema(description = "id列表")
    private List<Integer> ids;

    /**
     * 导出模板的id
     */
    @Schema(hidden = true)
    private Integer templateId;
    /**
     * 导出模板要填充数据的sheetName
     */
    @Schema(hidden = true)
    private String templateSheetName;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 是否维修
     */
    @Schema(description = "是否维修")
    private Boolean isMaintain;

    public String getFinalProcedureIds() {
        return CommonUtil.combineIdStr(procedureIds, procedureIds2);
    }
}
