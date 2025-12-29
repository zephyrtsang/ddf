package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author Chensn
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SyncRoleInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 角色名
     */
    private String role;
    /**
     * 小程序id
     */
    private List<String> appIds;
    /**
     * 用户名 或 pad唯一标识
     */
    private List<String> userNames;


}
