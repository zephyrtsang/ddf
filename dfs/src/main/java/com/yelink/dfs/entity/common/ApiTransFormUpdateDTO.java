package com.yelink.dfs.entity.common;

import com.yelink.dfscommon.constant.ApiTransFormStateEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * api转换 更新
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ApiTransFormUpdateDTO extends ApiTransFormAddDTO{

    @NotNull
    private Integer id;

    private ApiTransFormStateEnum state;
}
