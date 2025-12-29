package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSelectUserDTO {

    private WorkOrderSelectDTO workOrderSelectDTO;

    private String username;

}
