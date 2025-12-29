package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-物料二维码 配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialQRCodeConfDTO implements Serializable {

    /**
     * 二维码信息
     */
    private List<String> qrInfo;

    /**
     * 拼接符
     */
    private String splitJoint;

}
