package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/30 15:48
 */
@Data
@Builder
@ToString
public class LineProductionVO {

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;
    /**
     * 产出数
     */
    private Double produceQuantity;

}
