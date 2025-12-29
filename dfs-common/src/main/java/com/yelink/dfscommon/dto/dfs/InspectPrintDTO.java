package com.yelink.dfscommon.dto.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2025/1/15 15:45
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InspectPrintDTO {
    @Schema(description = "检验开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date inspectBeginTime;

    @Schema(description = "检验结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date inspectEndTime;

}
