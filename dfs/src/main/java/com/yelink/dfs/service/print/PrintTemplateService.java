package com.yelink.dfs.service.print;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.print.PrintTemplateEntity;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PrintTemplateService extends IService<PrintTemplateEntity> {


    /**
     * 查询列表
     *
     * @param current
     * @param size
     * @return
     */
    Page<PrintTemplateEntity> getList(Integer current, Integer size);

    /**
     * 新增打印模板
     *
     * @param entity
     */
    void addEntity(PrintTemplateEntity entity);

    /**
     * 修改打印模板
     *
     * @param entity
     */
    void updateEntity(PrintTemplateEntity entity);

    /**
     * 通过类型获取列表
     *
     * @param templateType
     * @return
     */
    List<PrintTemplateEntity> getListByType(String templateType);

}
