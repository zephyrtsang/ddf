package com.yelink.dfs.entity.target.metrics.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/15 11:27
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsProductOrderProcedureSelectDTO extends CommSelectPageDTO {

    private String productOrderNumber;
    /**
     * 工序编码
     */
    private String procedureCode;
    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 统计时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
}
