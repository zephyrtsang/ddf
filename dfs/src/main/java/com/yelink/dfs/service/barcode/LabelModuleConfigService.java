package com.yelink.dfs.service.barcode;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.barcode.LabelModuleConfigEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
public interface LabelModuleConfigService extends IService<LabelModuleConfigEntity> {

    /**
     * 新增或更新标签打印模块
     * @param list
     */
    void upsertLabelModule(List<LabelModuleConfigEntity> list);
}
