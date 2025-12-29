package com.yelink.dfs.service.impl.target;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.ModelService;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author idea
 */
public abstract class AbstractTopServiceImpl extends AbstractMethodServiceImpl {

    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private ModelService modelService;

    public static final int TOP_N = 5;

    public <T> List<TopI<T>> getTop(Map<T, Long> group) {
        List<TopI<T>> tops = group.entrySet().stream().map(entry -> {
                    TopI<T> topI = new TopI<>();
                    topI.setCount(entry.getValue());
                    topI.setO(entry.getKey());
                    return topI;
                })
                // 按照count 倒排
                .sorted((o1, o2) -> o2.getCount().compareTo(o1.getCount()))
                .collect(Collectors.toList());

        // 如果不够top排行
        if(tops.size() < TOP_N) {
            return Stream.concat(
                    tops.stream(),
                    // 放一个不存在的
                    Stream.generate(() -> {
                        TopI<T> topI = new TopI<>();
                        topI.setCount(null);
                        topI.setO(null);
                        return topI;
                    }).limit(TOP_N - tops.size())
            ).collect(Collectors.toList());
        }
        return tops;
    }

    public FacResult buildFac(List<RecordWorkOrderUnqualifiedEntity> defects, List<MaintainRecordEntity> maintains) {
        List<Integer> fids = Stream.concat(
                defects.stream().map(RecordWorkOrderUnqualifiedEntity::getFid),
                maintains.stream().map(MaintainRecordEntity::getFid)
        ).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<FacilitiesEntity> facilities = Collections.emptyList() ;
        // 模型相关
        Map<Integer, String> modelIdNameMap = new HashMap<>(8);
        if(CollUtil.isNotEmpty(fids)) {
            facilities = facilitiesService.listByIds(fids);
            List<Integer> modelIds = facilities.stream().map(FacilitiesEntity::getModelId).distinct().collect(Collectors.toList());
            if(CollUtil.isNotEmpty(modelIds)) {
                List<ModelEntity> models = modelService.listByIds(modelIds);
                modelIdNameMap = models.stream().collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
            }
        }
        Map<Integer, FacilitiesEntity> fidMap = facilities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, Function.identity()));
        return FacResult.builder().fidMap(fidMap).modelIdNameMap(modelIdNameMap).build();
    }

    @Data
    @Builder
    public static class FacResult{
        Map<Integer, FacilitiesEntity> fidMap;
        Map<Integer, String> modelIdNameMap;
    }

    @Data
    @ToString
    public static class TopI<T> {

        private Long count;
        private T o;
    }
}
