package com.yelink.dfs.entity.meta.dto;

import com.google.common.collect.Lists;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author idea
 */
@Data
public class AutoCheckedBoxDTO {

    /**
     * 前端'勾选/取消'前，已经勾选的功能点
     */
    private Set<Integer> defIdSet;

    /**
     * 当前操作（勾选/取消选择）的数据
     */
    private Set<Integer> selectDefIdSet;


    /**
     * false-变成保留， true-取消保留（eg: 如果包含，则还没点击之前就已经包含，因此true为取消勾选）
     * @return 勾选状态
     */
    public boolean getCheckedStatus() {
        if(this.defIdSet == null || this.selectDefIdSet == null) {
            throw new ResponseException(RespCodeEnum.PARAM_EXCEPTION);
        }
        return !this.defIdSet.containsAll(selectDefIdSet);
    }

    /**
     * 由于前端的操作，这里需要对'已有的勾选项进行'第一次操作
     * @return 前端'勾选/取消'后，已经勾选的功能点
     */
    public List<Integer> getCalDefIdList() {
        List<Integer> temp = Lists.newArrayList(this.defIdSet);
        if(getCheckedStatus()) {
            temp.addAll(this.selectDefIdSet);
        }else {
            temp.removeAll(this.selectDefIdSet);
        }
        return temp;
    }
}
