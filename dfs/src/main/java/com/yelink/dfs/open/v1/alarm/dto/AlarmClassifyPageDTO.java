package com.yelink.dfs.open.v1.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhenghengqiu
 * @Date 2022/10/13 16:04
 */
@Data
public class AlarmClassifyPageDTO {

    /**
     * 页码
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 页数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 处理人姓名
     */
    @Schema(description = "处理人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String alarmClassifyName;


}
