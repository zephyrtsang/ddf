package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfs.constant.common.config.MatchMethodEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;

/**
 * 业务配置-物料查询配置
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialQueryConfigDTO {

    /**
     * 编码匹配方式
     */
    private String codeMatchMethod;

    /**
     * 名称匹配方式
     */
    private String nameMatchMethod;

    public MatchMethodEnum toCodeMatchMethod() {
        return Optional.ofNullable(codeMatchMethod).map(MatchMethodEnum::getByCode).orElse(MatchMethodEnum.LIKE);
    }

    public MatchMethodEnum toNameMatchMethod() {
        return Optional.ofNullable(nameMatchMethod).map(MatchMethodEnum::getByCode).orElse(MatchMethodEnum.LIKE);
    }
}
