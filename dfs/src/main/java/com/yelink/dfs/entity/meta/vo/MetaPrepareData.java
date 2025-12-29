package com.yelink.dfs.entity.meta.vo;

import com.yelink.dfs.entity.meta.MetaDefEntity;
import lombok.Getter;

import java.util.Map;
import java.util.Set;

/**
 * @author idea
 */
@Getter
public class MetaPrepareData {

    private final Map<Integer, MetaDefEntity> defId2DefMap;

    private final Set<Integer> cleanDefIdSet;


    private final Set<Integer> checkedDefIdSet;

    public MetaPrepareData(Map<Integer, MetaDefEntity> defId2DefMap, Set<Integer> cleanDefIdSet, Set<Integer> checkedDefIdSet) {
        this.defId2DefMap = defId2DefMap;
        this.cleanDefIdSet = cleanDefIdSet;
        this.checkedDefIdSet = checkedDefIdSet;
    }
}
