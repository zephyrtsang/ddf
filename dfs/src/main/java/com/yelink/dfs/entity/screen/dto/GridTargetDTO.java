package com.yelink.dfs.entity.screen.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @date 2021/9/13 18:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GridTargetDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String targetName;
    private String targetCname;
    private String dataVal;
    private String unit;

}
