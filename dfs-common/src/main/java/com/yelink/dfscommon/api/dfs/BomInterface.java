package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.BomRawMaterialsQuantityDTO;
import com.yelink.dfscommon.entity.dfs.BomEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @description: 物料批次
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "dfs", path = "/api")
public interface BomInterface {

    /**
     * 在缓存中查询最新bom下的物料
     *
     * @param bomMap       缓存对象
     * @param materialCode 物料编码
     */
    @RequestMapping("/inner/latest/bom/cache")
    ResponseData getLatestBomMaterialByCodeInCache(@RequestBody Map<String, BomEntity> bomMap, @RequestParam String materialCode);

    /**
     * 获取最新的bom信息，只能获取一层，如果原料本身也是bom，不会把原料的原料找出来
     *
     * @param
     */
    @RequestMapping("/inner/latest/bom")
    ResponseData getLatestBom(@RequestParam String code, @RequestParam(required = false) Integer skuId);

    /**
     * 获取平铺bom列表
     *
     * @param rawMaterialCodes 物料编码
     * @return
     */
    @RequestMapping("/inner/bom/tile/list")
    ResponseData getBomTile(@RequestBody List<String> rawMaterialCodes);

    /**
     * 根据物料查询Bom列表
     * 只有生效状态的bom列表
     *
     * @param materialCode 物料编码
     * @return
     */
    @RequestMapping("/inner/list/by/material/sku")
    ResponseData getListByCodeAndSkuId(@RequestParam String materialCode, @RequestParam(required = false) Integer skuId);

    /**
     * 获取多级BOM（平铺结构）
     *
     * @param materialCode 物料编码
     * @return
     */
    @RequestMapping("/inner/next/bom/by/code")
    ResponseData getNextBomByCode(@RequestParam String materialCode, @RequestParam(required = false) Integer skuId, @RequestParam(required = false) String bomCode);

    /**
     * 获取多级BOM（树形结构）
     *
     * @param bomCode bom编号boms/multi/level
     * @return
     */
    @GetMapping("/inner/boms/multi/level")
    ResponseData getMultiLevelBom(@RequestParam(required = false) String materialCode, @RequestParam(required = false) Integer skuId, @RequestParam(required = false) String bomCode);

    /**
     * 获取BOM清单中物料的领料申请数量、领料数量、退料数量、当前领用数量。
     *
     * @param workOrderNumber 生产工单号
     * @param bomRawMaterials List
     * @return List<BomRawMaterialsQuantityDTO>
     */
    @PostMapping("/inner/get/bom/raw/quantity")
    ResponseData getBomRawMaterialsQuantity(@RequestParam String workOrderNumber,
                                            @RequestBody List<BomRawMaterialsQuantityDTO> bomRawMaterials);
}
