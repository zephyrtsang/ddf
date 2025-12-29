package com.yelink.dfs.entity.target.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/10/19 16:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TodayInputAndOutputDTO {
    private Double input;
    private Double output;
    private String time;
    private Double inProductionQuantity;

}
