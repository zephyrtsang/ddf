package com.yelink.dfs.service.event;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.event.DefaultEventDefinitionEnum;
import com.yelink.dfs.entity.event.EventDefinitionEntity;
import com.yelink.dfs.entity.event.dto.EventDefinitionExcelDTO;
import com.yelink.dfs.entity.event.dto.EventDefinitionVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
public interface EventDefinitionService extends IService<EventDefinitionEntity> {


    /**
     * 查询事件定义列表
     *
     * @param pageSize
     * @param currentPage
     * @param alarmClassifyName
     * @param eventDefinitionName
     * @return
     */
    Page<EventDefinitionEntity> listByPage(Integer pageSize, Integer currentPage, String alarmClassifyName, String eventDefinitionName);

    /**
     * 新增事件定义
     *
     * @param entity
     */
    void saveEventDefinition(EventDefinitionEntity entity);

    /**
     * 修改事件定义
     *
     * @param entity
     */
    void updateEventDefinition(EventDefinitionEntity entity);

    /**
     * 列表
     * @param eventClassifyId
     * @return
     */
    List<EventDefinitionVo> getAllList(Integer eventClassifyId);

    /**
     * 导入前预览
     * @param file 文件
     * @return 预览数据
     */
    JSONObject importExcel(MultipartFile file);

    /**
     * 导入保存
     * @param dtoList 导入的数据
     */
    void saveDefinitionImport(List<EventDefinitionExcelDTO> dtoList);

    /**
     * 明细
     * @param id id
     * @return 明细
     */
    EventDefinitionEntity detailEventDefinition(Integer id);

    /**
     * 获取默认的定义
     * @param definitionEnum 默认定义枚举
     * @return 默认定义
     */
    EventDefinitionEntity getDefaultDefinition(DefaultEventDefinitionEnum definitionEnum);
}
