package com.yelink.dfs.entity.capacity.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description: 每天的产能利用率实体类
 * @Author: SQ
 * @Date: 2022/2/18 14:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CapacityUtilizationDayDTO extends Model<CapacityUtilizationDayDTO> {

    /**
     * 产能利用率
     */
    private Double capacityUtilization;

    /**
     * '数据记录日期：日月年 例如：2022-02-11'
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date currentDay;
}
