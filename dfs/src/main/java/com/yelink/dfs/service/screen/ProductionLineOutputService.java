package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.screen.vo.ProductionLineOutputVO;

import java.util.List;

/**
 * Service
 * @author liangyurong
 * @date 2022-08-11
 */
public interface ProductionLineOutputService extends IService<RecordWorkOrderDayCountEntity> {

    /**
     * 获取某个车间的所有产线信息
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    List<ProductionLineOutputVO> getByGid(Integer gid, String startDate, String endDate);

}
