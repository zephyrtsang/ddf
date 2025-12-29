package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuang
 * @Date 2022-07-06 18:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CreateServiceNameDTO implements Serializable{

    private static final long serialVersionUID = 1L;

    /**
     * 服务名
     */
    private String serviceName;

}
