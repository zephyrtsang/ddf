package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.constant.wms.InputOrOutputRelateTypeEnum;
import com.yelink.dfscommon.dto.wms.StockInAndOutSelectDTO;
import com.yelink.dfscommon.dto.wms.StockInsertDTO;
import com.yelink.dfscommon.dto.wms.StockTypeDTO;
import com.yelink.dfscommon.dto.wms.StockUpdateDTO;
import com.yelink.dfscommon.entity.wms.StockInAndOutEntity;
import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhuangwq
 * @description: 调用仓储模块--出入库单  统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockInAndOutInterface {

    /**
     * 通过单号获取详细详情(关联物料、关联批次、关联单号)
     *
     * @param stockOrderNumber 出入库单据号
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/detail")
    ResponseData getDetailByOrderNumber(@RequestParam(value = "stockOrderNumber") String stockOrderNumber);

    /**
     * 通过单号获取简单详情
     *
     * @param stockOrderNumber 出入库单据号
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/simple/detail")
    ResponseData getSimpleDetailByOrderNumber(@RequestParam(value = "stockOrderNumber") String stockOrderNumber);

    /**
     * 通过多个单号获取简单列表
     *
     * @param stockOrderNumbers 出入库单据号
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/simple/list")
    ResponseData getSimpleListByOrderNumbers(@RequestBody List<String> stockOrderNumbers);

    /**
     * 通过关联单号获取出入库实体类
     *
     * @param relateOrder
     * @param inOrOutType
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/list/by_relate_order")
    ResponseData getStockByRelateOrder(@RequestParam(value = "relateOrder") String relateOrder,
                                       @RequestParam(value = "inOrOutType") String inOrOutType,
                                       @RequestParam(value = "relateType", required = false) String relateType);

    /**
     * 通过关联单号获取物料出入库数量
     *
     * @param relateOrder
     * @param inOrOutType
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/count/by_relate_order")
    ResponseData getStockCountByRelateOrder(@RequestParam(value = "relateOrder") String relateOrder, @RequestParam(value = "inOrOutType") String inOrOutType);

    /**
     * 通过关联单号获取物料出入库数量
     *
     * @param relateOrder
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/return/count/by_relate_order")
    ResponseData getReturnCountByRelateOrder(@RequestParam(value = "relateOrder") String relateOrder);

    /**
     * 查询入库单
     *
     * @param stockSelectDTO 查询条件
     * @param username       用户名
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/input/list")
    ResponseData getInputList(@RequestBody StockInAndOutSelectDTO stockSelectDTO, @RequestParam(value = "username", required = false) String username);


    /**
     * 查询出库单
     *
     * @param stockSelectDTO 查询条件
     * @param username       用户名
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/output/list")
    ResponseData getOutputList(@RequestBody StockInAndOutSelectDTO stockSelectDTO, @RequestParam(value = "username", required = false) String username);

    /**
     * 新增出入库单
     *
     * @param stockInAndOutEntity
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/save")
    ResponseData save(@RequestBody StockInAndOutEntity stockInAndOutEntity);

    /**
     * 更新出入库单
     *
     * @param stockInAndOutEntity
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/update")
    ResponseData updateById(@RequestBody StockInAndOutEntity stockInAndOutEntity);

    /**
     * 出库小程序，只获取生效状态及当天的完成状态的数据
     *
     * @param dto 查询对象
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/release_and_finish/list")
    ResponseData getReleaseOrFinishList(@RequestBody StockInAndOutSelectDTO dto);

    /**
     * 获取关联物料信息
     *
     * @param stockNos 出入库单据
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out_material/list")
    ResponseData getRelatedMaterialList(@RequestBody List<String> stockNos);

    /**
     * 更新物料
     *
     * @param stockMaterialDetailEntity 关联的物料
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out_material/update")
    ResponseData updateMaterialById(@RequestBody StockMaterialDetailEntity stockMaterialDetailEntity);

    /**
     * 批量更新物料
     *
     * @param stockMaterialDetailEntities 关联的物料
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out_material/update/batch")
    ResponseData updateBatchMaterialById(@RequestBody List<StockMaterialDetailEntity> stockMaterialDetailEntities);

    /**
     * 批量新增物料
     *
     * @param stockMaterialDetailEntities 关联的物料
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out_material/save/batch")
    ResponseData saveBatchMaterial(@RequestBody List<StockMaterialDetailEntity> stockMaterialDetailEntities);

    /**
     * 通过出入库单号获取销售订单
     *
     * @param stockOrder
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/sale_order")
    ResponseData getSaleOrderByStockOrder(@RequestParam(value = "stockOrder") String stockOrder);

    /**
     * 根据单号查询总入库数
     *
     * @param workOrderNumbers
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/quantity")
    ResponseData getInventoryQuantityByWorkOrders(@RequestBody List<String> workOrderNumbers);

    /**
     * 查询生产工单关联的 出入库单(除创建和取消状态)关联的物料记录
     *
     * @param workOrderNumber 工单号
     * @param relateTypeEnum 关联类型
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out_material/list/by_workOrderNumber")
    ResponseData listStockMaterialDetailsByType(@RequestParam(value = "workOrderNumber") String workOrderNumber, @RequestParam(value = "relateTypeEnum") InputOrOutputRelateTypeEnum relateTypeEnum);

    /**
     * 新增生效出入库单
     *
     * @param entity
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/create/release/order")
    ResponseData createReleasedInputOrOutputOrder(@RequestBody StockInAndOutEntity entity);

    /**
     * 修改出入库单
     *
     * @param entity
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/update/order")
    ResponseData checkStateBeforeUpdate(@RequestBody StockInAndOutEntity entity);

    /**
     * 工单查询出入库单
     *
     * @param workOrderNumber
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/list/by_workorder")
    ResponseData listByWorkOrder(@RequestParam(value = "workOrderNumber") String workOrderNumber);

    /**
     * 获取关联物料的出入库单
     *
     * @param materialCode
     * @param inOrOutType
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/list/material_code")
    ResponseData listByMaterialCode(@RequestParam(value = "materialCode") String materialCode,
                                    @RequestParam(value = "inOrOutType", required = false) String inOrOutType);



    /**
     * 新增生效出入库单
     *
     * @param stockInsertDTO
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/stocks/create/released")
    ResponseData createReleasedOrder(@RequestBody StockInsertDTO stockInsertDTO);

    /**
     * 新增生效出入库单
     *
     * @param stockUpdateDTO
     */
    @ExceptionCatch
    @PutMapping("/v1/open/stocks/update")
    ResponseData updateOrder(@RequestBody StockUpdateDTO stockUpdateDTO);

    /**
     * 新增生效出入库单
     *
     * @param id
     */
    @ExceptionCatch
    @GetMapping("/v1/open/stocks/detail/{id}")
    ResponseData getDetail(@PathVariable Integer id);

    /**
     * 获取出入库单据类型
     *
     * @param req
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/stocks/other/type/list")
    ResponseData page(@RequestBody StockTypeDTO req);


}

