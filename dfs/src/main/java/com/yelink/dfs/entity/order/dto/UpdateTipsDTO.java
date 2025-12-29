package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTipsDTO {

    /**
     * 修改成功
     */
    private String success;

    /**
     * 修改失败
     */
    private String fail;

    /**
     * 工单号（记录日志用）
     */
    private String workOrderNumber;
}
