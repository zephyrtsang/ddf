package com.yelink.dfs.entity.sys.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class DataPageDTO extends BasePageDTO {

    /**
     * 数据库
     */
    @NotNull
    private String targetModelId;


}
