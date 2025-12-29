package com.yelink.dfs.service.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;

import java.util.List;

/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface DataxProductOrderService extends IService<DataxProductOrderEntity> {

    /**
     * 数据量太大的话，调用ams太卡了，重写一个
     * @param states 状态
     * @return 生产订单列表
     */
    List<ProductOrderEntity> getNecessaryList(List<Integer> states);
}
