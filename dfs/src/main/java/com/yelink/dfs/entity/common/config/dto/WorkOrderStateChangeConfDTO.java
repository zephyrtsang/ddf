package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-BOM默认值配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderStateChangeConfDTO implements Serializable {

    /**
     * 完成态改投产/挂起态(单选)
     */
    private Boolean enable;

    /**
     * 允许配置的角色(多选)
     */
    private List<String> roles;

}
