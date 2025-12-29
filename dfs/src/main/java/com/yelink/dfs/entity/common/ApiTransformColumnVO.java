package com.yelink.dfs.entity.common;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * api转换 列名
 * @author shiqidi
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiTransformColumnVO {

    private String originColumn;

    public String getUnderLineCase() {
        return StrUtil.toUnderlineCase(originColumn);
    }
    public String getCamelCase() {
        return StrUtil.toCamelCase(originColumn);
    }
}
