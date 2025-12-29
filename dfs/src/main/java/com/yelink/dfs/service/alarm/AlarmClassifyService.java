package com.yelink.dfs.service.alarm;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyDescDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyVo;
import com.yelink.dfs.entity.model.ModelSnapshot;

import java.util.List;

/**
 * @author yangyang
 * @Date 2021/11/4 10:15
 */
public interface AlarmClassifyService extends IService<AlarmClassifyEntity> {

    /**
     * 获取告警分类中的关键字段
     *
     * @return
     */
    List<AlarmClassifyDescDTO> getAlarmClassifyField();


    /**
     * 查询告警分类列表
     *
     * @param pageSize
     * @param currentPage
     * @param alarmClassifyName
     * @return
     */
    Page<AlarmClassifyEntity> listByPage(Integer pageSize, Integer currentPage, String alarmClassifyName);

    /**
     * 获取告警分类详情
     *
     * @param alarmClassifyId
     * @param fobSnapshot
     * @param abnormalInformation
     * @return
     */
    String getAlarmClassifyDetail(Integer alarmClassifyId, ModelSnapshot fobSnapshot, String abnormalInformation);

    /**
     * 获取告警定义的告警分类
     *
     * @return
     */
    List<AlarmClassifyVo> getAlarmClassifyName();

    /**
     * 通过分类编号获取entity
     *
     * @param alarmClassifyCode
     * @return
     */
    AlarmClassifyEntity getByCode(String alarmClassifyCode);

    /**
     * 修改告警类型
     *
     * @param entity
     * @return
     */
    Boolean updateAlarmClassify(AlarmClassifyEntity entity);

    /**
     * 新增告警类型
     *
     * @param entity
     * @return
     */
    AlarmClassifyEntity addAlarmClassify(AlarmClassifyEntity entity);

    /**
     * 获取告警类型详细信息
     *
     * @param id
     * @return
     */
    AlarmClassifyEntity getAlarmClassifyDetail(Integer id);

}
