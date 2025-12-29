package com.yelink.dfs.entity.sys.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author idea
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DataPageVO {

    /**
     * 数据库
     */
    private Map<String, String> columnCodeNameMap;

    private Page<LinkedHashMap<String, Object>> page;

    private String targetCnName;

}
