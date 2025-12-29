package com.yelink.dfs.entity.metrics.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class StaffWorkOrderPageDTO extends BasePageDTO {



    @Schema(description = "工单号，精确查询")
    private String workOrderNumber;
    @Schema(description = "工单号，模糊查询")
    private String workOrderNumberLike;

    @Schema(description = "记录时间-下限，yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTimeLower;
    @Schema(description = "记录时间-上限，yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTimeUpper;

    @Schema(description = "物料编码，模糊查询")
    private String materialCodeLike;
    @Schema(description = "物料名称，模糊查询")
    private String materialNameLike;


    @Schema(description = "用户名称集合")
    private List<String> username;

    @Schema(description = "工作中心id集合")
    private List<Integer> workCenterIds;

    @Schema(description = "车间id集合")
    private List<Integer> gids;

    @Schema(description = "工序名称集合")
    private List<String> procedureName;
}
