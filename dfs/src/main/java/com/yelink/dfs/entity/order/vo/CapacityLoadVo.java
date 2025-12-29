package com.yelink.dfs.entity.order.vo;

import com.yelink.dfs.entity.order.dto.WorkingHoursDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Map;

/**
 * @author xiong
 * @Date 2021/8/25 10:42
 * 给前端展示产能负荷
 */
@Data
@Builder
@ToString
@AllArgsConstructor
public class CapacityLoadVo {
    /**
     * 车间名称
     */
    private String gridName;
    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 负荷数据
     */
    private Map<String, List<WorkingHoursDTO>> data;

}
