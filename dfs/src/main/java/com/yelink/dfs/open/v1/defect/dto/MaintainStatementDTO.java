package com.yelink.dfs.open.v1.defect.dto;

import cn.hutool.json.JSONUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainStatementDTO {

    @Schema(description = "物料名称")
    private String materialName;


    @Schema(description = "工单名称")
    private String workOrderName;


    @Schema(description = "工厂型号")
    private String factoryModel;


    @Schema(description = "关联生产订单")
    private String productOrderNumber;


    @Schema(description = "关联销售订单")
    private String saleOrderNumber;


    @Schema(description = "物料规格")
    private String standard;


    @Schema(description = "上报日期")
    private String date;


    @Schema(description = "工单号")
    private String workOrder;


    @Schema(description = "产线id")
    private Integer lineId;


    @Schema(description = "制造单元名称")
    private String lineName;


    @Schema(description = "工位id")
    private Integer fid;


    @Schema(description = "工位名称")
    private String fname;


    @Schema(description = "物料编码")
    private String materialCode;


    @Schema(description = "完成数量")
    private Double finishCount;


    @Schema(description = "维修数量")
    private Integer maintainCount;

    public static MaintainStatementDTO convertToOpen(com.yelink.dfs.entity.maintain.dto.MaintainStatementDTO origin) {
        return JSONUtil.toBean(JSONUtil.toJsonStr(origin), MaintainStatementDTO.class);
    }
}
