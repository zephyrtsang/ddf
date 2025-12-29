package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeDefectEntity;
import java.util.List;


/**
 * 消息配置绑定的不良
 * @author wuzhipan
 * @Date 2023-09-19 16:12
 */
public interface InfoNoticeDefectService extends IService<InfoNoticeDefectEntity> {

    /**
     * 新增关联不良
     *
     * @param configId
     * @param defects
     */
    void addDefects(Integer configId, List<InfoNoticeDefectEntity> defects);

    /**
     * 删除关联不良
     *
     * @param configId
     */
    void removeByConfigId(Integer configId);

    /**
     * 获取关联不良
     *
     * @param id
     * @return
     */
    List<InfoNoticeDefectEntity> getByConfigId(Integer id);
}
