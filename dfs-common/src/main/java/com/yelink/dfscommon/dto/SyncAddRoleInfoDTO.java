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
public class SyncAddRoleInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 用户名
     */
    private String userName;
    /**
     * 角色列表
     */
    private List<String> roleNames;

}
