package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-报工数量校验配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainLocationMachineConfigDTO implements Serializable {



    /**
     * 匹配订单流水码归属工单(单选)
     */
    private String orderWorkOrderSelect;


}
