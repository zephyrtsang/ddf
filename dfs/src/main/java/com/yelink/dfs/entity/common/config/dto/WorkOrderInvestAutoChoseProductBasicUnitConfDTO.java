package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-投产自动选基本生产单元 配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderInvestAutoChoseProductBasicUnitConfDTO implements Serializable {

    /**
     * 是否启用
     */
    private Boolean enable;

    /**
     * 投产自动点击确定(单选)
     */
    private Boolean clickOk;

}
