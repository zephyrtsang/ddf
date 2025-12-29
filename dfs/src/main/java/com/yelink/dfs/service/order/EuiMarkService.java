package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.EuiMarkEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
public interface EuiMarkService extends IService<EuiMarkEntity> {

    /**
     * 通过ReportLineId查询
     *
     * @param id
     * @param type
     * @return
     */
    List<EuiMarkEntity> getEuiMarkByIdAndType(Integer id, String type);


    /**
     * 删除计数器记录id
     *
     * @param recordId
     * @param type
     */
    void removeEuiMarkByIdAndType(Integer recordId, String type);

    /**
     * 根据recordId、eui、type插入或者更新记录
     *
     * @param eui
     * @param currentCountId
     * @param now
     * @param recordId
     * @param type
     */
    void saveOrUpdateEuiMark(String eui, Integer currentCountId, Date now, Integer recordId, String type);


}

