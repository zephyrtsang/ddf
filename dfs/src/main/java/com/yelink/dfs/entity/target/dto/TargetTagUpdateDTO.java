package com.yelink.dfs.entity.target.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 指标标签
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class TargetTagUpdateDTO  extends TargetTagInsertDTO{

    /**
     * 主键
     */
    @NotNull
    private Integer id;

}
