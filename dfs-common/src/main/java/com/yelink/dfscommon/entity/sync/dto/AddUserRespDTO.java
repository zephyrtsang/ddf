package com.yelink.dfscommon.entity.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AddUserRespDTO {
    private static final long serialVersionUID = 1L;

    /**
     * keycloak id
     */
    private String id;

    private String username;
    private String imUserName;
    private String enabled;
    private String firstName;
    private String lastName;

}
