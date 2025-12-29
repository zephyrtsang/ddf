package com.yelink.dfs.service.feed;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.feed.MaintainMaterialRecordEntity;

import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Date 2022/3/29 18:03
 */
public interface MaintainMaterialRecordService extends IService<MaintainMaterialRecordEntity> {

    /**
     * 获取质检返工记录对应的质检材料说明记录
     * @param maintainId
     * @return
     */
     List<MaintainMaterialRecordEntity> listByMaintainId(Integer maintainId);


    /**
     * 根据质检反馈定义拿到需要上报质检返工记录
     *
     * @param startTime
     * @param endTime
     * @return
     */
    List<MaintainMaterialRecordEntity> listByBackDefine(Date startTime, Date endTime);
}
