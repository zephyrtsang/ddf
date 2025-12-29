package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 工位信息
 * @time 2021/7/22 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FacilitiesDTO implements Serializable {
    /**
     * 设施id
     */
    private Integer fid;
    /**
     * 设施名称
     */
    private String fname;

    /**
     * 管理员真实姓名
     */
    private String magNickname;

    /**
     * 状态
     */
    private Integer state;

}
