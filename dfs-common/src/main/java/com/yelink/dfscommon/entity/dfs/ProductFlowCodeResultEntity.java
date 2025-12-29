package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 流水记录保存结果返回
 * @author: shuang
 * @time: 2023/3/15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeResultEntity {

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;

    /**
     * 码
     */
    @Schema(description = "码")
    private String productFlowCode;

    /**
     * 码记录ID
     */
    @Schema(description = "码记录ID")
    private Integer codeRecordId;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private String type;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    private Integer craftProcedureId;

    /**
     * 工艺工序名称
     */
    @Schema(description = "工艺工序名称")
    private String craftProcedureName;

    /**
     * 工艺工序别名
     */
    @Schema(description = "工艺工序别名")
    private String craftProcedureAlias;
    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_time")
    private Date reportTime;


}
