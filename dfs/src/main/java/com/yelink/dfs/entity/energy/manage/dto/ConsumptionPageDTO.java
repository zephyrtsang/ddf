package com.yelink.dfs.entity.energy.manage.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ConsumptionPageDTO extends BasePageDTO {


    private String deviceNames;

    private String deviceCodes;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date start;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date end;

    /**
     * 时间单位： 日 / 月
     */
    private String timeUnit;

    /**
     * 车间id
     */
    private String gids;

    /**
     * 内部获取的
     */
    private List<Integer> deviceIds;
    private String tableName;

}
