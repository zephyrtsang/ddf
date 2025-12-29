package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.constant.Constant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 查询条件构建器
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderWrapperDTO {

    private String productOrderNumber;

    private String workCenterIds;

    private String procedureIds;

    private String teamIds;

    private String lineIds;

    private String deviceIds;

    public static List<Integer> parseIdToList(String ids) {
        if(StringUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return Arrays.stream(ids.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
    }
}
