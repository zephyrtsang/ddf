package com.yelink.dfs.open.v1.mongodb.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MongodbAddDTO extends CommSelectPageDTO {

    /**
     * 表名
     */
    @Schema(description = "表名")
    private String collectionName;

    /**
     * 内容
     */
    @Schema(description = "内容")
    private Map object;


}
