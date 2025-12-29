package com.yelink.dfs.open.v1.mongodb.dto;

import com.alibaba.fastjson.JSONObject;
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
public class MongodbUpdateByIdDTO {

    /**
     * 内容
     */
    @Schema(description = "内容")
    private JSONObject object;

    /**
     * 表名
     */
    @Schema(description = "表名")
    private String collectionName;


}
