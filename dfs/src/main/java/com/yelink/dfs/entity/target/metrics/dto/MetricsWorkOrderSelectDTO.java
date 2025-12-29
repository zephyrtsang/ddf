package com.yelink.dfs.entity.target.metrics.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.SortDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/8/15 16:45
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsWorkOrderSelectDTO extends CommSelectPageDTO {
    private String states;
    private String productOrderNumber;
    private String saleOrderNumber;
    private String materialCode;
    private String materialName;
    private String gridIds;
    private String lineIds;
    private String teamIds;
    private String deviceCodes;
    /**
     * 关联资源
     */
    private String relevanceName;


    private String workOrderNumber;
    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date timeStartTime;
    /**
     * 最新统计时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date timeEndTime;
    /**
     * 合格率筛选
     */
    private String qualifiedRate;
    /**
     * 完成率筛选
     */
    private String finishRate;

    private List<SortDTO> sortList;

    private List<String> workOrderNumberList;
}
