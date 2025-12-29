package com.yelink.dfs.service.notice;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.InfoNoticeProcedureEntity;

import java.util.List;


/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface InfoNoticeProcedureService extends IService<InfoNoticeProcedureEntity> {

    /**
     * 新增关联工序
     *
     * @param configId
     * @param procedures
     */
    void addProcedures(Integer configId, List<InfoNoticeProcedureEntity> procedures);

    /**
     * 删除关联工序
     * @param configId
     */
    void removeByConfigId(Integer configId);

    List<InfoNoticeProcedureEntity> getByConfigId(Integer id);

}
