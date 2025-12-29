package com.yelink.dfs.entity.maintain.dto;

import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainRecordQueryDTO extends BaseLimitCountPageDTO {
    @Schema(description = "工单号")
    private String workOrder;

    //@Schema(description = "工位id")
    //private List<Integer> fid;
    @Schema(description = "工位id,多个逗号分割")
    private String fid;

    @Schema(description = "物料编号")
    private String materialCode;

    @Schema(description = "工厂型号")
    private String factoryModel;

    //@Schema(description = "维修类型")
    //private List<String> maintainType;
    @Schema(description = "维修类型,多个逗号分割")
    private String maintainType;

    @Schema(description = "创建时间起始")
    private String start;

    @Schema(description = "创建时间截止")
    private String end;

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "分页大小")
    private Integer size;

    // -----2.16.2 新增--------


    @Schema(description = "记录号")
    private String serialNumber;

    @Schema(description = "流水码")
    private String barCode;

    @Schema(description = "流水码（精确查询）")
    private String fullBarCode;

    @Schema(description = "维修项目")
    private String maintainName;

    //@Schema(description = "故障类型(问题类别)")
    //private List<String> faultType;
    @Schema(description = "故障类型(问题类别),多个逗号分割")
    private String faultType;

    //@Schema(description = "关联故障工位id")
    //private List<Integer> faultFid;
    @Schema(description = "关联故障工位id,多个逗号分割")
    private String faultFid;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "不良代号")
    private String defectCode;

    @Schema(description = "不良名称")
    private String defectName;

    @Schema(description = "物料规格")
    private String materialStandard;

    @Schema(description = "生产订单")
    private String productOrderNumber;

    @Schema(description = "销售订单")
    private String saleOrderNumber;

    @Schema(description = "工单名称")
    private String workOrderName;

    @Schema(description = "操作员")
    private String createByName;

    /**
     * 质检结果
     */
    @Schema(description = "质检结果id(多个逗号分割)")
    private String maintainResultType;

    /**
     * 工作中心id(多个逗号分割)
     */
    @Schema(description = "工作中心id(多个逗号分割)")
    private String workCenterId;
    /**
     * 工序id(多个逗号分割)
     */
    @Schema(description = "工序id(多个逗号分割)")
    private String procedureIds;

    /**
     * 指定返修工艺工序
     */
    @Schema(description = "指定返修工艺工序id(多个逗号分割)")
    private String backCraftProcedureId;

    private List<Integer> defectIds;
    private List<Integer> workCenterIdList;
    private List<String> workOrderNumbers;
    private List<Integer> fids;
    private List<String> maintainTypes;
    private List<Integer> faultFids;
    private List<String> faultTypes;
    /**
     * 质检结果
     */
    @Schema(description = "质检结果id(多个逗号分割)")
    private List<Integer> maintainResultTypes;

    /**
     * 指定返修工艺工序
     */
    @Schema(description = "指定返修工艺工序id(多个逗号分割)")
    private List<Integer> backCraftProcedureIds;

    @Schema(description = "问题物料原始码")
    private String replaceMaterial;

    @Schema(description = "问题物料名称")
    private String replaceMaterialName;

    /**
     * 扫码记录id
     */
    private Set<Integer> codeRecordIds;
}
