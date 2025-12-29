package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.text.ParseException;


/**
 * @author Chensn
 * @description: 静置区库存看板接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockInterface {

    /**
     * 在库总览
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/stock/overview")
    ResponseData getStockOverview(@RequestParam(value = "warehouseCode") String warehouseCode);

    /**
     * 今日出入库总览
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/inout/stock/today")
    ResponseData getInAndOutStockToday(@RequestParam(value = "warehouseCode") String warehouseCode) throws IOException, ClassNotFoundException;

    /**
     * 在库时长分布图
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/stock/time/length")
    ResponseData getInStockTimeLength(@RequestParam(value = "warehouseCode") String warehouseCode);

    /**
     * 日库存趋势图
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/daily/stock/trend/chart")
    ResponseData getDailyStockTrendChart(@RequestParam(value = "warehouseCode") String warehouseCode) throws ParseException;

    /**
     * 在库时长最长 Top5产品批次
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/stock/time/max/top")
    ResponseData getInStockTimeMaxTop(@RequestParam(value = "warehouseCode") String warehouseCode);

    /**
     * 在库量最多 Top5产品批次
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/stock/number/max/top")
    ResponseData getInStockNumMaxTop(@RequestParam(value = "warehouseCode") String warehouseCode);

    /**
     * 在库量最少 Top5产品名称
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/inner/stock/number/min/top")
    ResponseData getStockNumMinTop(@RequestParam(value = "warehouseCode") String warehouseCode);

    /**
     * 获取仓库列表
     */
    @ExceptionCatch
    @RequestMapping("/inner/stock/warehouse/list")
    ResponseData getStockWarehouseList();

    /**
     * 获取成品入库数
     *
     * @param inputDateAfter
     * @return
     */
    @ExceptionCatch
    @RequestMapping(value = "/inner/stock/work/order/input/after/date", method = RequestMethod.GET)
    ResponseData getWorkOrderInputCountAfterDate(@RequestParam(value = "inputDateAfter") Long inputDateAfter);

    /**
     * 获取指定日期的成品入库数
     *
     * @param inputDate
     * @return
     */
    @ExceptionCatch
    @RequestMapping(value = "/inner/stock/work/order/input/date", method = RequestMethod.GET)
    ResponseData getWorkOrderInputCountByDate(@RequestParam(value = "inputDate") Long inputDate);

    /**
     * 除了不良库，获取所有库该物料数量总和
     *
     * @param materialCode 物料编码
     * @return
     */
    @ExceptionCatch
    @RequestMapping(value = "/inner/all/inventory", method = RequestMethod.GET)
    ResponseData getAllInventoryEntityByMaterialCode(@RequestParam(value = "materialCode") String materialCode);

    @ExceptionCatch
    @RequestMapping(value = "/inner/get/warehouseGroup", method = RequestMethod.GET)
    public ResponseData getWarehouseGroup(@RequestParam(value = "userName") String userName);
}
