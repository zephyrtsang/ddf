package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2024/6/21 10:51
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateShortcutParamDTO {
    private String title;
    private Integer weight;
    private Integer categoryId;
    private String label;
    private String parameter;
    private String shortDescription;
    private String appId;
    private String iconUrl;

}
