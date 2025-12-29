package com.yelink.dfs.service.impl.print;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.print.PrintTemplateTypeEnum;
import com.yelink.dfs.entity.print.PrintTemplateEntity;
import com.yelink.dfs.mapper.print.PrintTemplateMapper;
import com.yelink.dfs.service.print.PrintTemplateService;
import com.yelink.dfscommon.constant.ResponseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class PrintTemplateServiceImpl extends ServiceImpl<PrintTemplateMapper, PrintTemplateEntity> implements PrintTemplateService {


    /**
     * 查询列表
     *
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<PrintTemplateEntity> getList(Integer current, Integer size) {
        LambdaQueryWrapper<PrintTemplateEntity> wrapper = new LambdaQueryWrapper<>();
        Page<PrintTemplateEntity> page = this.page(new Page<>(current, size), wrapper);
        List<PrintTemplateEntity> records = page.getRecords();
        setNameForList(records);
        return page;
    }

    /**
     * 处理名称
     *
     * @param records
     */
    private void setNameForList(List<PrintTemplateEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        for (PrintTemplateEntity entity : records) {
            entity.setTemplateTypeName(PrintTemplateTypeEnum.getNameByType(entity.getTemplateType()));
        }
    }

    @Override
    public void addEntity(PrintTemplateEntity entity) {
        String name = entity.getName();
        if (StringUtils.isBlank(name)) {
            throw new ResponseException("名称不可为空");
        }
        PrintTemplateEntity templateEntity = getEntityByName(name);
        if (templateEntity != null) {
            throw new ResponseException("模板名称已存在");
        }
        this.save(entity);

    }

    private PrintTemplateEntity getEntityByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        return this.lambdaQuery().eq(PrintTemplateEntity::getName, name).one();
    }

    @Override
    public void updateEntity(PrintTemplateEntity entity) {
        String name = entity.getName();
        if (StringUtils.isBlank(name)) {
            throw new ResponseException("名称不可为空");
        }
        PrintTemplateEntity templateEntity = getEntityByName(name);
        if (templateEntity != null && !templateEntity.getId().equals(entity.getId())) {
            throw new ResponseException("模板名称已存在");
        }
        this.updateById(entity);
    }

    /**
     * 通过类型获取列表
     *
     * @param templateType
     * @return
     */
    @Override
    public List<PrintTemplateEntity> getListByType(String templateType) {
        if (StringUtils.isBlank(templateType)) {
            return new ArrayList<>();
        }
        return this.lambdaQuery().eq(PrintTemplateEntity::getTemplateType, templateType).list();
    }
}
