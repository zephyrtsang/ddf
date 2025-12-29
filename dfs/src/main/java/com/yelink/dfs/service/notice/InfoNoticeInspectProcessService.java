package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeInspectProcessEntity;

import java.util.List;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeInspectProcessService extends IService<InfoNoticeInspectProcessEntity> {

    /**
     * 新增关联送检阶段
     *
     * @param configId
     * @param inspectProcesses
     */
    void addInspectProcesses(Integer configId, List<InfoNoticeInspectProcessEntity> inspectProcesses);

    /**
     * 删除关联送检阶段
     *
     * @param configId
     */
    void removeByConfigId(Integer configId);

    List<InfoNoticeInspectProcessEntity> getByConfigId(Integer id);

}
