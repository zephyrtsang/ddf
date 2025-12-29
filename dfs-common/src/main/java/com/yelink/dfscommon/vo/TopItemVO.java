package com.yelink.dfscommon.vo;

import cn.hutool.core.collection.CollUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 用于计算topN的每一项
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TopItemVO {
    private Object code;
    private String name;

    private Double count;

    public static List<TopItemVO> getTopN(List<TopItemVO> items, int topN) {
        if(CollUtil.isEmpty(items)) {
            return Collections.emptyList();
        }
        // 根据数量倒排, 并将没有名字的剔除
        List<TopItemVO> sorted = items.stream().filter(e-> e.getName() != null).sorted(Comparator.comparing(TopItemVO::getCount, Comparator.reverseOrder())).collect(Collectors.toList());
        // TopN集合
        List<TopItemVO> topN1List = sorted.stream().limit(Math.min(items.size(), topN)).collect(Collectors.toList());
        // 如果还有没有进入topN的则进入其他
        if(items.size() > topN) {
            double topCount = topN1List.stream().map(TopItemVO::getCount).reduce(Double::sum).orElse(0d);
            double allCount = items.stream().map(TopItemVO::getCount).reduce(Double::sum).orElse(0d);
            double otherCount = allCount - topCount;
            if(otherCount > 0) {
                return Stream.concat(
                        topN1List.stream(),
                        Stream.of(TopItemVO.builder().count(otherCount).name("其他").build())
                ).collect(Collectors.toList());
            }
        }
        return topN1List;
    }
}
