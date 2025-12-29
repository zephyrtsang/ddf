package com.yelink.dfs.manager.cube;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CubeDTO {

    private String queryType;
    private List<CuberResultDTO> results;
    private Boolean slowQuery;

    @Data
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CuberResultDTO {
        private List<JSONObject> data;
        private String lastRefreshTime;
        private Integer total;
        private Boolean slowQuery;

    }

    public static <T> T convertToEntity(JSONObject jsonObject, Class<T> clazz) {
        List<String> keys = new ArrayList<>(jsonObject.keySet());
        for (String key : keys) {
            if (key.contains(".")) {
                Object value = jsonObject.get(key);
                jsonObject.remove(key);
                List<String> strings = Arrays.asList(key.split("\\."));
                jsonObject.put(strings.get(strings.size() - 1), value);
            }
        }
        return jsonObject.toJavaObject(clazz);
    }

}
