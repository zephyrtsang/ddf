package com.yelink.dfs.open.v1.mongodb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MongodbSelectByIdDTO {

    /**
     * _id
     */
    @Schema(description = "_id")
    private String _id;


    /**
     * 表名
     */
    @Schema(description = "表名")
    private String collectionName;


}
