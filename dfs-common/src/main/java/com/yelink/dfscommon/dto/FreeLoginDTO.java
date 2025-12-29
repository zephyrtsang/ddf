package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author Chensn
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FreeLoginDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 设备唯一标识
     */
    private String username;

    /**
     * 设备中文名
     */
    private String zhName;

    /**
     * 是否开启免密登陆
     */
    private Integer freeLogin;



}
