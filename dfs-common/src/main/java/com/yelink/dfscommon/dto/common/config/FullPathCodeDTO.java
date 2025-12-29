package com.yelink.dfscommon.dto.common.config;

import com.yelink.dfscommon.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FullPathCodeDTO implements Serializable {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码")
    private String fullPathCode;

    @Schema(description = "模块编码")
    private String moduleCode;

    public String getModuleCode() {
        if (StringUtils.isBlank(moduleCode)) {
            return Constants.BASE_FIELD;
        }
        return moduleCode;
    }

}
