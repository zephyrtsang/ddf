package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.ams.order.MaterialListDTO;
import com.yelink.dfscommon.dto.wms.RefreshStackInventoryDTO;
import com.yelink.dfscommon.dto.wms.RefreshStockInventoryDTO;
import com.yelink.dfscommon.dto.wms.StockInventoryOpenDTO;
import com.yelink.dfscommon.dto.wms.StockInventorySelectDTO;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/31 19:18
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockInventoryDetailInterface {

    /**
     * 查询物料对应的库存数量
     *      可以通过业务单元查询
     */
    @ExceptionCatch
    @PostMapping("/inventory_detail/quantity")
    ResponseData queryMaterialInventoryQuantity(@RequestBody List<StockMaterialDetailEntity> materialDetails);

    /**
     * 通过物料编号获取当前库存 （物料在不同仓库求和）
     *
     * @param code 物料编码
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/by/code")
    ResponseData getStockInventoryByCode(@RequestParam(value = "code") String code);

    /**
     * 根据查询条件获取唯一的物料台账信息
     *
     * @param selectDTO 查询条件
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/one")
    ResponseData getOne(@RequestBody StockInventorySelectDTO selectDTO);

    /**
     * 新增
     *
     * @param entity 物料台账对象
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/save")
    ResponseData save(@RequestBody StockInventoryDetailEntity entity);

    /**
     * 批量新增
     *
     * @param entities 物料台账对象
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/save/batch")
    ResponseData saveBatch(@RequestBody List<StockInventoryDetailEntity> entities);

    /**
     * 通过id删除物料台账信息
     *
     * @param id 台账id
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/delete/{id}")
    ResponseData deleteById(@PathVariable(value = "id") Integer id);

    /**
     * 更新物料台账信息
     *
     * @param inventoryDetailEntity 物料台账
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/update")
    ResponseData updateById(@RequestBody StockInventoryDetailEntity inventoryDetailEntity);

    /**
     * 批量更新物料台账信息
     *
     * @param inventoryDetailEntities 物料台账
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/update/batch")
    ResponseData updateBatch(@RequestBody List<StockInventoryDetailEntity> inventoryDetailEntities);

    /**
     * 计算、记录库存变化
     *
     * @param dto 刷新库存数量DTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/cal")
    ResponseData calculateInventory(@RequestBody RefreshStockInventoryDTO dto);

    /**
     * 获取仓库内台账信息
     *
     * @param selectDTO 查询条件
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/list")
    ResponseData getList(@RequestBody StockInventorySelectDTO selectDTO);

    /**
     * 库存同步
     *
     * @param list
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/synchronize")
    ResponseData inventorySynchronize(@RequestBody List<StockInventoryDetailEntity> list);

    /**
     * 针对已上架的批次，刷新库位库存数
     *
     * @param
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/in_and_out/refresh/stock_location/quantity")
    ResponseData refreshStockLocationQuantity(@RequestBody RefreshStackInventoryDTO dto);

    /**
     * 通过物料编码查询对应的仓库编码
     *
     * @param materialCode
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/get/warehouse/codes")
    ResponseData getWarehouseCodesByCode(@RequestParam(value = "materialCode") String materialCode);

    /**
     * 通过仓库ID、物料编号获取entity
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/get/List/codes")
    ResponseData getListByCodes(@RequestParam(value = "warehouseId") Integer warehouseId, @RequestBody Collection<String> materielCodes);

    /**
     * 智能推荐：获取标准件和替代件的库存数量、替代数量
     *
     * @param dtos
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_inventory/get/material_list/quantity")
    ResponseData getRecommendQuantityByMaterialList(@RequestBody List<MaterialListDTO> dtos);

    /**
     * 通过接口拿仓库物料信息
     *
     * @param stockInventoryDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/stocks/inventory/selectInventoryList")
    ResponseData selectInventoryList(@RequestBody StockInventoryOpenDTO stockInventoryDTO);
}
