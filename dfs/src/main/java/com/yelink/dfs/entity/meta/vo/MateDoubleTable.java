package com.yelink.dfs.entity.meta.vo;

import cn.hutool.core.collection.CollectionUtil;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.Getter;

import java.util.Collections;
import java.util.Set;

/**
 * @author idea
 */
@Getter
public class MateDoubleTable {
    /**
     * 主表id集合
     */
    private final Set<Integer> mainSet;
    /**
     * 附属表id集合
     */
    private final Set<Integer> attachedSet;

    /**
     * 主表id + 附属表id 集合
     */
    private final Set<Integer> allSet;

    /**
     *
     * @param mainSet 主表
     * @param attachedSet 附属表
     */
    public MateDoubleTable(Set<Integer> mainSet, Set<Integer> attachedSet) {
        this.mainSet = mainSet;
        this.attachedSet = attachedSet;
        this.allSet = CollectionUtil.unionDistinct(mainSet, attachedSet);
        if(mainSet.size() + attachedSet.size() != allSet.size()) {
            throw new ResponseException("构造的输入值异常. main: "+ mainSet +", attached:" + attachedSet);
        }
    }

    public MateDoubleTable() {
        this.mainSet = Collections.emptySet();
        this.attachedSet = Collections.emptySet();
        this.allSet = Collections.emptySet();
    }

    /**
     * 是否为空
     */
    public boolean isEmpty() {
        return CollectionUtil.isEmpty(allSet);
    }
}
