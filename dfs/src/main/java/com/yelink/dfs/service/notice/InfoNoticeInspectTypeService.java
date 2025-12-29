package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeInspectTypeEntity;

import java.util.List;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeInspectTypeService extends IService<InfoNoticeInspectTypeEntity> {

    /**
     * 新增关联送检类型
     *
     * @param configId
     * @param inspectTypes
     */
    void addInspectTypes(Integer configId, List<InfoNoticeInspectTypeEntity> inspectTypes);

    /**
     * 删除关联送检类型
     *
     * @param configId
     */
    void removeByConfigId(Integer configId);

    List<InfoNoticeInspectTypeEntity> getByConfigId(Integer id);

}
