package com.yelink.dfscommon.dto.wms.osOrder;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Schema
public class WmsOsOrderDTO {
    @NotEmpty
    @Schema(description = "委外订单号")
    private String orderNo;
    @NotNull
    @Schema(description = "类型(OsOrderTypeEnum) 1-委外订单 2-委外订单收货单 3-委外订单入库单 4-委外订单用料清单 5-委外补料出库单 6-委外超耗出库单 7-委外退料入库单 8-委外领料出库单")
    private Integer type;
    @Schema(description = "关联单据类型(OsOrderTypeEnum) 1-委外订单 2-委外订单收货单 3-委外订单入库单 4-委外订单用料清单 5-委外补料出库单 6-委外超耗出库单 7-委外退料入库单 8-委外领料出库单")
    private Integer refType;
    @Schema(description = "关联单据号")
    private String refOrderNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "计划时间")
    private Date planTime;
    @Schema(description = "申请人名称")
    private String applyUserName;
    @Schema(description = "申请人联系电话")
    private String applyUserPhone;
    @Schema(description = "仓库ID")
    private Long warehouseId;
    @Schema(description = "仓库名称")
    private String warehouseName;
    @Schema(description = "仓管员名称")
    private String warehouseUserName;
    @Schema(description = "仓管员联系电话")
    private String warehouseUserPhone;
    @Schema(description = "审批人名称")
    private String approverUserName;
    @Schema(description = "状态 1-编辑 2-生效 3-完成 4-关闭 5-取消")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "原因")
    private String reason;
    @Schema(description = "创建者")
    private String createBy;
    @Schema(description = "更新者")
    private String modifyBy;

    @Schema(description = "物料列表")
    private List<WmsOsOrderMaterialDTO> materialList;
}