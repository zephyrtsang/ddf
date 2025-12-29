package com.yelink.dfs.open.v2.code.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeRecordAddDTO {
    @Schema(description = "条码号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "工艺工序id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer craftProcedureId;

    @Schema(description = "关联单号")
    private String relationNumber;

    @Schema(description = "工位编码")
    private String fcode;

    @Schema(description = "状态(1-完成 2-失效 3-失败 默认不填是完成)")
    private Integer state;

    @Schema(description = "上报人")
    private String reportBy;

    @Schema(description = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "版本号")
    private Integer version;

    @Schema(description = "上报人签名地址")
    private String reportSignatureUrl;

    @Schema(description = "是否计入关联单据完成数")
    private Boolean isReport;
    public boolean isReport() {
        return Boolean.TRUE.equals(isReport); // 安全转换 Boolean -> boolean
    }

    @Schema(description = "是否计入关联单据投入数")
    private Boolean isInput;
    public boolean isInput() {
        return Boolean.TRUE.equals(isInput); // 安全转换 Boolean -> boolean
    }
 }

