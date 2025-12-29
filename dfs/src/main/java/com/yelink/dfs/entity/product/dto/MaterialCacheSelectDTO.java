package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.constant.common.config.MatchMethodEnum;
import com.yelink.dfs.entity.common.config.dto.MaterialQueryConfigDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;


/**
 * 物料缓存查询入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialCacheSelectDTO {

    private String likeCode;

    private String likeName;

    /**
     * 查询配置
     */
    private MaterialQueryConfigDTO queryConfig;


    public MaterialQueryConfigDTO getQueryConfig() {
        return Optional.ofNullable(queryConfig).orElse(new MaterialQueryConfigDTO());
    }

    public MatchMethodEnum toCodeMatchMethod() {
        return getQueryConfig().toCodeMatchMethod();
    }

    public MatchMethodEnum toNameMatchMethod() {
        return getQueryConfig().toNameMatchMethod();
    }

}
