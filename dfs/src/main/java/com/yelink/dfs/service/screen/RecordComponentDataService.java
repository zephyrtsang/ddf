package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.screen.ComponentMethodEnum;
import com.yelink.dfs.entity.screen.RecordComponentDataEntity;

import java.util.Date;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-11-09 14:47
 */
public interface RecordComponentDataService extends IService<RecordComponentDataEntity> {

    /**
     * 获取枚举获取对应组件对应时间的数据
     *
     * @return
     */
    String getComponentData(ComponentMethodEnum componentMethodEnum, Date date) throws Exception;
}
