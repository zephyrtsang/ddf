package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.TargetAlarmEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.dto.TargetAlarmAddDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmSelectDTO;
import com.yelink.dfs.entity.target.dto.TargetAlarmUpdateDTO;
import com.yelink.dfs.entity.target.vo.TargetAlarmVO;

import java.util.LinkedHashMap;
import java.util.List;


/**
 * @author idea
 */
public interface TargetAlarmService extends IService<TargetAlarmEntity> {

    void detail(Integer id);

    List<TargetAlarmVO> getList(TargetAlarmSelectDTO dto);

    void add(TargetAlarmAddDTO dto);

    void edit(TargetAlarmUpdateDTO dto);

    void delete(Integer id);

    void deleteByTargetName(String targetName);


    /**
     * 触发内部指标
     * @param targetModel 指标模型
     * @param originTargetDataList 内置指标数据(从指标表)
     */
    void triggerAlarmInner(TargetModelEntity targetModel, List<?> originTargetDataList);
    /**
     * 触发自定义指标
     * @param targetModel 指标模型
     * @param originTargetDataList 自定义指标数据(不是从指标表, 而是数据源)
     */

    void triggerDiyAlarm(TargetModelEntity targetModel, List<LinkedHashMap<String, Object>> originTargetDataList);

}
