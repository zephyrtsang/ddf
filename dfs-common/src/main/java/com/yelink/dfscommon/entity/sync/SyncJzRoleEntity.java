package com.yelink.dfscommon.entity.sync;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author Chensn
 * @Describtion dfs同步精制角色Entity
 * @Date 2022-03-25 12:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SyncJzRoleEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * role keycloak Id
     */
    private String id;

    /**
     * 角色名称
     */
    private String name;

    private String description;
    private String scopeParamRequired;
    private String composite;
    private String clientRole;



}
