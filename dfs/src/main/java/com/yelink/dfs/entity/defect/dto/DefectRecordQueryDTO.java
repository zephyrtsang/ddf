package com.yelink.dfs.entity.defect.dto;

import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordQueryDTO extends BaseLimitCountPageDTO {

    private String workOrder;

    private String workOrderNumber;

    private List<String> workOrderNumbers;

    private String materialCode;

    private String factoryModel;

    private List<Integer> fid;

    private List<String> defectType;

    private String start;

    private String end;

    /**
     * 关联资源名称
     */
    private String relevanceResourceName;
    /**
     * 关联资源名称
     */
    private String relevanceResourceNames;

    /**
     * 工作中心名称
     */
    private String workCenterName;

    /**
     * 生产基本单元
     */
    private String lineIds;
    private String deviceIds;
    private String teamIds;

    /**
     * 记录号
     */
    private String serialNumber;
    /**
     * 流水码
     */
    private String sequenceId;
    /**
     * 流水码(精确查询)
     */
    private String fullSequenceId;
    /**
     * 不良项目
     */
    private String abnormalName;
    /**
     * 备注
     */
    private String remark;
    /**
     * 操作员
     */
    private String createByName;
    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 物料规格
     */
    private String materialStandard;
    /**
     * 生产订单
     */
    private String productOrderNumber;
    /**
     * 销售订单
     */
    private String saleOrderNumber;
    /**
     * 工单名称
     */
    private String workOrderName;

    private Integer current;

    private Integer size;

    private List<Integer> state;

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

    /**
     * 是否过滤合格记录
     */
    @Schema(description = "是否过滤合格记录")
    private Boolean isFilterQualified;

    /**
     * 扩展字段1
     */
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 扩展字段2
     */
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 扩展字段3
     */
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 扩展字段4
     */
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 扩展字段5
     */
    private String recordWorkOrderUnqualifiedExtendFive;

    /**
     * id列表
     */
    private List<Integer> ids;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

}
