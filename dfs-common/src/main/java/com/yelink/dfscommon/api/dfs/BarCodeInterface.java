package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.dfs.BarCodeDTO;
import com.yelink.dfscommon.dto.dfs.BarCodeSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @description: 物料批次
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "dfs", path = "/api")
public interface BarCodeInterface {


    /**
     * 通过批次号查询物料批次实体类
     *
     * @param scanCode
     * @return
     */
    @GetMapping("/inner/bar/code")
    ResponseData getByBarCode(@RequestParam String scanCode);

    /**
     * 通过批次号查询物料批次实体类
     *
     * @param scanCodeId
     * @return
     */
    @GetMapping("/inner/bar/codeId")
    ResponseData getByBarCodeId(@RequestParam String scanCodeId);

    /**
     * 通过查询条件查询物料批次实体列表
     *
     * @param selectDTO 查询条件
     * @return
     */
    @RequestMapping("/inner/bar_code/list/barcode")
    ResponseData getList(@RequestBody BarCodeSelectDTO selectDTO);

    /**
     * 添加条码业务逻辑
     *
     * @param barCodeDTO
     * @return
     */
    @RequestMapping("/inner/bar_code/add")
    ResponseData addBarCode(@RequestBody BarCodeDTO barCodeDTO);

    /**
     * 新增批次
     *
     * @param barCodeDTO
     * @return
     */
    @RequestMapping("/inner/save")
    ResponseData saveBarCode(@RequestBody BarCodeDTO barCodeDTO);

    /**
     * 批量新增批次
     *
     * @param barCodeDTOs
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/barcode/batch/save")
    ResponseData batchSaveBarCode(@RequestBody List<BarCodeDTO> barCodeDTOs);

    /**
     * 更新批次
     *
     * @param barCodeDTOs 批次对象
     * @return
     */
    @RequestMapping("/inner/bar/code/update")
    ResponseData updateBatchById(@RequestBody List<BarCodeDTO> barCodeDTOs);

    /**
     * 批次状态更新到dfs
     *
     * @param barcode
     * @param state
     * @return
     */
    @RequestMapping("/inner/bar/code/update/state")
    ResponseData updateStateByBarCode(@RequestParam(value = "barcode") String barcode,
                                      @RequestParam(value = "state") Integer state);

    /**
     * 删除关联单号对应的批次, 如果有传materielCodes, 则删除关联单号对应物料的批次
     *
     * @param relateNumber
     * @param materielCodes
     * @return
     */
    @PostMapping("/inner/bar/code/delete/by/relate/number")
    ResponseData deleteBarCodeByRelateNumber(@RequestParam String relateNumber, @RequestBody(required = false) List<String> materielCodes);
}
