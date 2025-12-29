package com.yelink.dfs.entity.target.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.ToString;

/**
 * 指标标签
 * @author shiqidi
 */
@Data
@ToString
public class TargetTagInsertDTO{


    /**
     * 编码
     */
    @NotEmpty
    private String code;

    /**
     * 名称
     */
    @NotEmpty
    private String name;




}
