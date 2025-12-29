package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FullPathCodeSelectDTO extends FullPathCodeDTO implements Serializable {

    /**
     * 响应结果实体类名称
     */
    @Schema(description = "响应结果实体类名称")
    private String className;

}
