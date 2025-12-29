package com.yelink.dfs.service.event;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.event.EventClassifyEntity;
import com.yelink.dfs.entity.event.dto.EventClassifyDescDTO;
import com.yelink.dfs.entity.event.dto.EventClassifyVo;
import com.yelink.dfs.entity.event.dto.EventDetailTempDTO;
import com.yelink.dfs.entity.model.ModelSnapshot;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
public interface EventClassifyService extends IService<EventClassifyEntity> {


    /**
     * 获取事件分类中的关键字段
     *
     * @return
     */
    List<EventClassifyDescDTO> getEventClassifyField();

    /**
     * 查询事件分类列表
     *
     * @param pageSize
     * @param currentPage
     * @param eventClassifyName
     * @return
     */
    Page<EventClassifyEntity> listByPage(Integer pageSize, Integer currentPage, String eventClassifyName);


    /**
     * 获取事件分类详情
     *
     * @param eventClassifyId
     * @param fobSnapshot
     * @return
     */
    String getEventClassifyDetail(Integer eventClassifyId, ModelSnapshot fobSnapshot);

    /**
     * 获取事件定义的事件分类
     *
     * @return
     */
    List<EventClassifyVo> getEventClassifyName();

    /**
     * 通过分类编号获取entity
     *
     * @param eventClassifyCode
     * @return
     */
    EventClassifyEntity getByCode(String eventClassifyCode);

    /**
     * 修改事件类型
     *
     * @param entity
     * @return
     */
    Boolean updateEventClassify(EventClassifyEntity entity);

    /**
     * 新增事件类型
     *
     * @param entity
     * @return
     */
    Boolean addEventClassify(EventClassifyEntity entity);

    /**
     * 获取事件类型详细信息
     *
     * @param id
     * @return
     */
    EventClassifyEntity getEventClassifyDetail(Integer id);

    /**
     * 删除事件类型
     *
     * @param id
     * @return
     */
    Boolean remove(Integer id);

    /**
     * 获取事件的字段列表(用于pad端新增事件)
     *
     * @param classifyId
     * @return
     */
    List<EventDetailTempDTO> getEventFieldList(Integer classifyId);

    /**
     * 通过字段的值判断当前字段的列表(用于pad端新增事件)
     *
     * @param currentEname
     * @param fieldList
     * @return
     */
    List<String> getCurrentFieldList(String currentEname, List<EventDetailTempDTO> fieldList);

}
