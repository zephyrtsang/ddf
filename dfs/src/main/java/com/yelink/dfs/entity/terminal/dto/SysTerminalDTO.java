package com.yelink.dfs.entity.terminal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 * @Date 2022-01-12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysTerminalDTO {

    /**
     * 设备id
     */
    private Integer id;
    /**
     * 设备名称
     */
    private String name;
    /**
     * 设备eui
     */
    private String mac;
}
