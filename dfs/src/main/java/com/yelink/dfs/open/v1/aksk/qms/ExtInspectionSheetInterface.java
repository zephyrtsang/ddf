package com.yelink.dfs.open.v1.aksk.qms;

import com.yelink.dfscommon.dto.qms.InspectionSheetSelectDTO;
import com.yelink.dfscommon.entity.qms.InspectionSheetEntity;
import com.yelink.dfscommon.pojo.PageResult;


/**
 * @author zhuangwq
 * @description: 调用qms对外 送检单接口
 * @time 2023/3/3 10:35
 */
public interface ExtInspectionSheetInterface {

    /**
     * 通过Id查询生产订单信息
     */
    PageResult<InspectionSheetEntity>  getList(InspectionSheetSelectDTO inspectionSheetSelectDTO);


}
