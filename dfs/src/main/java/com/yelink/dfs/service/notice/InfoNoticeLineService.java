package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeLineEntity;

import java.util.List;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeLineService extends IService<InfoNoticeLineEntity> {

    /**
     * 新增关联产线
     *
     * @param configId
     * @param lines
     */
    void addLines(Integer configId, List<InfoNoticeLineEntity> lines);

    /**
     * 删除关联产线
     *
     * @param configId
     */
    void removeByConfigId(Integer configId);

    /**
     * 获取关联产线
     *
     * @param id
     * @return
     */
    List<InfoNoticeLineEntity> getByConfigId(Integer id);
}
