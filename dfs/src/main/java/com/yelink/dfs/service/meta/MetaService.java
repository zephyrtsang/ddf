package com.yelink.dfs.service.meta;

import com.yelink.dfs.entity.meta.MetaDefEntity;
import com.yelink.dfs.entity.meta.dto.AutoCheckedBoxDTO;
import com.yelink.dfs.entity.meta.vo.TruncateTaskProgressVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author idea
 */
public interface MetaService {

    /**
     * 获取分组列表
     * @return 通过groupName分组
     */
    Map<String, List<MetaDefEntity>> groupList();

    /**
     * 试运行清理数据
     * *需要清理的是未勾选的
     * @param defIdList 前端勾选的功能点的id
     */
    void flushNoCheckedMetaTable(List<Integer> defIdList);

    /**
     * 当前端进行勾的时候，根据关联关系进行联动，将所有需要保留的功能点返回
     * @return  所有需要保留的功能点(包含之前已经勾选的)
     */
    Set<Integer> autoCheckBox(AutoCheckedBoxDTO autoCheckedBoxDTO);

    /**
     * 获取任务进度
     * @return 进度
     */
    TruncateTaskProgressVO getTaskProcess();


}
