package com.yelink.dfs.open.v1.ocs.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderScreenListDTO {

    /**
     * 工单
     */
    private Integer todayOrderCount;

    /**
     * 物料编号
     */
    private Page<WorkOrderScreenPageDTO> page;

}
