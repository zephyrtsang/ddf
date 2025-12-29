package com.yelink.dfs.entity.target.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 模型统计的配置
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ModelStatConfigPreviewVO {


    private List<Item> lines;

    private List<Item> device;

    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {

        private Integer modelId;

        private String modelName;

        private String configSituation;
    }

}
