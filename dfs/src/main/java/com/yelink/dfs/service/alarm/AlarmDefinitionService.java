package com.yelink.dfs.service.alarm;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.alarm.DefaultAlarmDefinitionEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionBatchUpdateDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionExcelDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionVo;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailTempDTO;
import com.yelink.dfscommon.entity.CommonType;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author yangyang
 * @Date 2021/11/4 10:17
 */
public interface AlarmDefinitionService extends IService<AlarmDefinitionEntity> {

    AlarmDefinitionEntity getOneByAlarmDefinitionCode(String definitionCode);

    /**
     * 获取告警定义中的告警级别
     *
     * @return
     */
    List<CommonType> getAlarmDefinitionLevel();

    /**
     * 获取告警定义中的数据来源
     *
     * @return
     */
    List<CommonType> getAlarmDataSources();

    /**
     * 查询告警定义列表
     *
     * @param pageSize
     * @param currentPage
     * @param alarmClassifyName
     * @param alarmLevelName
     * @return
     */
    Page<AlarmDefinitionEntity> listByPage(Integer pageSize, Integer currentPage, String alarmClassifyName, String alarmLevelName, String alarmDefinitionName);

    /**
     * 新增告警定义
     *
     * @param entity
     */
    void saveAlarmDefinition(AlarmDefinitionEntity entity);

    /**
     * 修改告警定义
     *
     * @param entity
     */
    void updateAlarmDefinition(AlarmDefinitionEntity entity);

    /**
     * 告警定义导入预览
     *
     * @param file
     * @return
     * @throws IOException
     */
    JSONObject importExcel(MultipartFile file) throws IOException;


    /**
     * 获取所有告警定义
     *
     * @param alarmClassifyId
     * @return
     */
    List<AlarmDefinitionVo> getAllList(Integer alarmClassifyId, Integer classifyId);

    /**
     * 获取所有的告警定义ID
     *
     * @return
     */
    List<AlarmDefinitionVo> getAlarmDefinitionId();

    /**
     * 保存告警定义的导入
     *
     * @param alarmDefinitionExcelDTOS
     */
    void saveDefinitionImport(List<AlarmDefinitionExcelDTO> alarmDefinitionExcelDTOS);


    /**
     * 根据code进行查询告警定义
     *
     * @param code
     * @return
     */
    AlarmDefinitionEntity getDefinitionByCode(String code);

    /**
     * 删除告警类型
     *
     * @param id
     * @return
     */
    Boolean removeAlarmClassifyById(Integer id);

    /**
     * 通过字段的值判断当前字段的列表(用于pad端新增事件)
     *
     * @param currentEname
     * @param fieldList
     * @return
     */
    List<String> getCurrentFieldList(String currentEname, List<AlarmDetailTempDTO> fieldList);

    /**
     * 通过设备分类id查询绑定的告警定义列表
     *
     * @param deviceModelId
     * @return
     */
    List<AlarmDefinitionEntity> listByModelId(Integer deviceModelId);

    /**
     * 明细
     *
     * @param id
     * @return
     */
    AlarmDefinitionEntity detailAlarmDefinition(Integer id);

    /**
     * 获取默认的定义
     *
     * @param definitionEnum 默认定义枚举
     * @return 默认定义
     */
    AlarmDefinitionEntity getDefaultDefinition(DefaultAlarmDefinitionEnum definitionEnum);

    /**
     * 批量编辑告警定义
     *
     * @param
     * @return
     */
    void batchUpdate(AlarmDefinitionBatchUpdateDTO dto, String username,
                     com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * 批量编辑处理进度
     *
     * @return
     */
    String getBatchUpdateProgress();

}
