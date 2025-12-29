package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommMaterialSkuEntitySelectDTO;
import com.yelink.dfscommon.dto.MaterialCodeAndSkuIdSelectDTO;
import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.MaterialsSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @author xiong
 * @Date 2021/12/21 17:11
 */
@FeignClient(value = "dfs", path = "/api")
public interface MaterialInterface {
    /**
     * 通过物料编号获取物料详细信息(包括获取名称信息)
     *
     * @param code
     * @return
     */
    @RequestMapping("/inner/materials/detail/{code}")
    ResponseData detail(@PathVariable(value = "code") String code);

    /**
     * 通过物料编号和skuId获取物料详细信息(包括获取名称信息)
     *
     * @param code
     * @return
     */
    @RequestMapping("/inner/materials/detail/code/skuId")
    ResponseData detailByCodeAndSkuId(@RequestParam String code, @RequestParam(required = false) Integer skuId);

    /**
     * 通过物料编号获取物料信息(不包括任何名称转换信息)
     *
     * @param code
     * @return
     */
    @RequestMapping("/inner/materials/simple/detail/{code}")
    ResponseData simpleDetail(@PathVariable(value = "code") String code);

    /**
     * 通过物料编号和skuId获取物料信息(不包括任何名称转换信息)
     *
     * @param code
     * @return
     */
    @RequestMapping("/inner/materials/simple/detail/code/skuId")
    ResponseData simpleDetailByCodeAndSkuId(@RequestParam String code, @RequestParam(required = false) Integer skuId);

    /**
     * 通过物料编号和skuId获取物料信息
     *
     * @param codeAndSkuIds
     * @return
     */
    @PostMapping("/inner/materials/list/simple/material/codes/skuIds")
    ResponseData listSimpleMaterialByCodesAndSkuIds(@RequestBody List<MaterialCodeAndSkuIdSelectDTO> codeAndSkuIds);

    /**
     * 根据 codes 查询物料列表信息
     *
     * @param materialCodes 多个逗号分割
     * @return
     */
    @RequestMapping("/inner/materials/list/code")
    ResponseData getMaterialsByCodes(@RequestBody String materialCodes);

    /**
     * 根据codes查询物料列表信息
     *
     * @param materialCodes
     * @return
     */
    @RequestMapping(value = "/inner/materials/simple/list/code", method = RequestMethod.POST)
    ResponseData getSimpleMaterialsByCodes(@RequestBody List<String> materialCodes);

    /**
     * 根据  查询物料列表信息
     *
     * @param materialsSelectDTO
     * @return
     */
    @RequestMapping("/inner/materials/list/codes")
    ResponseData getList(@RequestBody MaterialsSelectDTO materialsSelectDTO);

    /**
     * 获取生效物料列表
     *
     * @return
     */
    @RequestMapping("/inner/materials/list")
    ResponseData getMaterialRelease();

    /**
     * 根据物料规格和物料名称模糊查询 符合条件的物料code
     *
     * @param materialFields
     * @return
     */
    @RequestMapping("/inner/materials/condition/codes")
    ResponseData listCodesByCondition(@RequestBody CommMaterialEntitySelectDTO materialFields);

    /**
     * 根据物料和sku查询 符合条件的物料code和skuId
     *
     * @param skuSelectDTO
     * @return
     */
    @RequestMapping("/inner/materials/sku/condition/codes")
    ResponseData listCodesAndSkuIdsByCondition(@RequestBody CommMaterialSkuEntitySelectDTO skuSelectDTO);

    /**
     * 通过code获取物料信息
     * @param code
     * @return
     */
    @RequestMapping("/inner/get/material/by/code")
    ResponseData getMaterialEntityByCode(@RequestParam String code);

    /**
     * 通过code和skuId获取物料信息
     * @param code
     * @return
     */
    @RequestMapping("/inner/get/material/by/code/skuId")
    ResponseData getEntityByCodeAndSkuId(@RequestParam String code, @RequestParam(required = false) Integer skuId);

    /**
     * 通过code获取该物料关联的附件
     *
     * @param code
     * @return
     */
    @GetMapping("/inner/list/file")
    ResponseData listFileByCode(@RequestParam String code);

    /**
     * 通过id获取物料
     *
     * @param materialIds
     * @return
     */
    @GetMapping("/inner/list/id")
    ResponseData listByIds(@RequestBody List<Integer> materialIds);

    /**
     * 根据ids查询物料sku列表信息
     *
     * @param skuIds
     * @return
     */
    @RequestMapping("/inner/materials/sku/list/ids")
    ResponseData getSkusByIds(@RequestBody Set<Integer> skuIds);

    /**
     * 通过id获取物料
     *
     * @param materialIds
     * @return
     */
    @RequestMapping("/inner/entity/list/ids")
    ResponseData getMaterialEntityListByIds(@RequestBody List<Integer> materialIds);

    @PostMapping("/inner/coeds/list/materialFields")
    ResponseData materialCodesByMaterialFields(@RequestBody MaterialEntitySelectDTO materialFields);

    /**
     * 查询物料的检验控制方式配置
     *
     * @param materialCodes
     * @return
     */
    @PostMapping("/inner/list/material/inspect/method")
    ResponseData listMaterialInspectMethod(@RequestBody List<String> materialCodes);

}
