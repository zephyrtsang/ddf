package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Chensn
 * @description
 * @Date 2023/03/09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JzUseRoleDTO {
    private static final long serialVersionUID = 1L;

    private String userName;

    private List<JzSyncRoleDTO> roles;

}
