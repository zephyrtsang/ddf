package com.yelink.dfs.open.v1.code.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 扫码记录修改实体
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCodeRecordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 生产流水码id
     */
    @Schema(description = "扫码记录id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;


    /**
     * 创建时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 创建时间
     */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;


    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;


    /**
     * 上报人
     */
    @Schema(description = "上报人")
    private String reportBy;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

}
