package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author sunwu
 * @Date 2022/9/20 16:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ListColorConfigDTO extends FullPathCodeDTO implements Serializable {


    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 颜色
     */
    private String colorIdentifier;

    /**
     * 显示文本
     */
    private String textValue;

}
