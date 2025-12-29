package com.yelink.dfs.open.v1.aksk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 调用第三方接口需要用到的对象
 * @author zhuangweiqin
 * @Date 2023-05-26 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RelatedMaterialResponseDTO {

    /**
     * 物料编码
     */
    private Boolean isExistRelatedData;

    /**
     * 关联表名
     */
    private String relatedTableNickName;


}
