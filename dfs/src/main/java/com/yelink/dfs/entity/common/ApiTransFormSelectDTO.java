package com.yelink.dfs.entity.common;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import com.yelink.dfscommon.constant.ApiTransFormStateEnum;
import com.yelink.dfscommon.constant.HttpMethod;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * api转换 查询
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ApiTransFormSelectDTO extends BasePageDTO {

    private String name;
    private String code;

    private HttpMethod requestMethod;

    private ApiTransFormStateEnum state;

}
