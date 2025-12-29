package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveTemplateControlEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveTemplateControlService extends IService<ApproveTemplateControlEntity> {

    /**
     * 查询控件信息
     *
     * @param templateId
     * @return
     */
    List<ApproveTemplateControlEntity> getControlList(Integer templateId);

    /**
     * 保存控件
     *
     * @param templateEntity
     */
    void add(ApproveTemplateEntity templateEntity);

}
