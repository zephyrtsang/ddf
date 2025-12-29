package com.yelink.dfs.entity.energy.manage.dto;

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
public class DeviceDTO {



    /**
     * 设备编号
     */
    private String code;

    /**
     * 设备名称
     */
    private String name;

}
