package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-报工隐藏数量为0的记录
 *
 * @author shiqidi
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportHideZeroDTO implements Serializable {

    /**
     * 是否启用
     */
    private Boolean enable;


}
