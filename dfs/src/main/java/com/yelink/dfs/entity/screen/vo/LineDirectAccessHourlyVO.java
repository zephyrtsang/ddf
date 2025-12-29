package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 各个 产线每小时直通数
 * @author shiqidi
 */
@Data
@Builder
@ToString
public class LineDirectAccessHourlyVO {


    @JsonFormat(pattern = "yyyy-MM-dd HH", timezone = "GMT+8")
    private Date recordDate;

    private List<LineDirectAccessHourlyItemVO> lineItems;

}
