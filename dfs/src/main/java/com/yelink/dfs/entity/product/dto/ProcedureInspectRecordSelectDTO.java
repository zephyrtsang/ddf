package com.yelink.dfs.entity.product.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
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
 * @Date 2022/8/4 20:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
public class ProcedureInspectRecordSelectDTO extends CommSelectPageDTO {

    /**
     * 流水号
     */
    @Schema(description = "流水号")
    private String flowCode;

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * 工作中心id (多个逗号分割)
     */
    @Schema(description = "工作中心id (多个逗号分割)")
    private String workCenterId;

    /**
     * 生产基本单元查询对象
     */
    private List<productBasicUnitDTO> productBasicUnitDTOS;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号（模糊匹配）")
    private String saleOrderNumber;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号（模糊匹配）")
    private String productOrderNumber;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号")
    private String customerCode;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureNames;

    /**
     * 工序检验项名称
     */
    @TableField(value = "工序检验项名称")
    private String inspectionNames;

    /**
     * 物料对象
     */
    private MaterialEntitySelectDTO materialFields;

    /**
     * 上报人名称
     */
    @Schema(description = "上报人名称")
    private String reporterName;

    /**
     * 上报开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "上报开始时间 yyyy-MM-dd HH:mm:ss")
    private String reportStartTime;
    /**
     * 上报结束时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "上报结束时间 yyyy-MM-dd HH:mm:ss")
    private String reportEndTime;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class productBasicUnitDTO {

        /**
         * 工作中心类型
         */
        private String workCenterType;
        /**
         * 生产基本单元id
         */
        private Integer id;

    }


}
