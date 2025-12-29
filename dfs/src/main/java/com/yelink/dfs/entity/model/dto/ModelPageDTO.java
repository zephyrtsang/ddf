package com.yelink.dfs.entity.model.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 模型分页
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ModelPageDTO extends BasePageDTO {

    @NotNull
    private String type;
    private String name;
    private String code;
}
