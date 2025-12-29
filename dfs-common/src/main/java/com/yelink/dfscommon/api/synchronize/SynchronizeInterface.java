package com.yelink.dfscommon.api.synchronize;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangxioacheng
 * @description: 数据同步统一接口
 * @time 2021/8/18 12:23
 */
@FeignClient(value = "dfs-synchronize", path = "/synchronize")
public interface SynchronizeInterface {

    /**
     * 处理同步数据
     *
     * @param tableName
     * @return
     */
    @RequestMapping("/deal")
    ResponseData deal(@RequestParam String tableName);

    /**
     * 获取同步数据
     *
     * @param tableName
     * @return
     * @throws Exception
     */
    @RequestMapping("/getData")
    ResponseData getData(@RequestParam String tableName) throws Exception;


    /**
     * 插入订单数据
     *
     * @param o
     * @return
     * @throws Exception
     */
    @RequestMapping("/workOrder/insert")
    ResponseData insertWorkOrder(@RequestBody Object o);

    /**
     * 工单入库
     *
     * @param workOrderNumber
     * @param fFinishQty
     * @param fQuaQty
     * @return
     * @throws Exception
     */
    @RequestMapping("/workOrder/put/in")
    ResponseData WorkOrderBePutIn(@RequestParam String workOrderNumber, @RequestParam Integer fFinishQty, @RequestParam Integer fQuaQty);

    /**
     * 同步数据
     *
     * @param tableName
     * @return
     */
    @RequestMapping("/syn/table")
    ResponseData synTable(@RequestParam String tableName);

    /**
     * 插入同步记录
     *
     * @param tableName
     * @param isSuccess
     * @param data
     * @param des
     * @return
     */
    @RequestMapping("/insert/syn/record")
    ResponseData insertSynRecord(@RequestParam String tableName, @RequestParam Boolean isSuccess, @RequestParam String data, @RequestParam String des);
}
