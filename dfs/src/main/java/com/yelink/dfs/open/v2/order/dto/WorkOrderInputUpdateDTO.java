package com.yelink.dfs.open.v2.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工单投入记录表
 * @author Chensn *
 * @Date 2022-06-21 09:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderInputUpdateDTO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 投入数
     */
    @Schema(description = "投入数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double input;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String operation;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;
}
