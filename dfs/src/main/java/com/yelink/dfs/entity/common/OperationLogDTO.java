package com.yelink.dfs.entity.common;

import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogDTO {

    /**
     * 日期
     */
    @Schema(description = "日期")
    private String date;
    /**
     * 操作日志list
     */
    @Schema(description = "操作日志list")
    private List<OperationLogEntity> list;

}
