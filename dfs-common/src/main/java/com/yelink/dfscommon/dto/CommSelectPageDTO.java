package com.yelink.dfscommon.dto;

import com.asyncexcel.core.ExportRow;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author sunwu
 * @Date 2022/8/4 20:34
 */
@Data
public class CommSelectPageDTO extends ExportRow {

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新时间 yyyy-MM-dd HH:mm:ss")
    private String updateStartTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新时间 yyyy-MM-dd HH:mm:ss")
    private String updateEndTime;
}
