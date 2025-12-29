package com.yelink.dfs.open.v1.outpt.dto;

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
 * @Date: 2022/6/15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OutputDTO {

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    private Double count;
    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    private Double unqualified;
    /**
     * 时间
     */
    @Schema(description = "时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date date;


}

