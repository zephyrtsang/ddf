package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.DefectRecordPicEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-22 14:32
 */
public interface DefectRecordPicService extends IService<DefectRecordPicEntity> {

    /**
     * 保存不良图片
     * @param list
     */
    void add(List<RecordWorkOrderUnqualifiedEntity> list);
}
