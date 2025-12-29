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
public class SyncDeleteRoleDTO implements Serializable{
    private static final long serialVersionUID = 1L;

    /**
     * 平台标识
     */
    private String tag;

    /**
     * 角色名
     */
    private String role;
}
