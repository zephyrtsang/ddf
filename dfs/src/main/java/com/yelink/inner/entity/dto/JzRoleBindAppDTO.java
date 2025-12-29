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
public class JzRoleBindAppDTO {

    private String roleName;

    private List<String> bindApplicationIds;

    private List<String> unbindApplicationIds;

}
