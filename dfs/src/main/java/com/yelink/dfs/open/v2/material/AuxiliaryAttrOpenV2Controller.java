package com.yelink.dfs.open.v2.material;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrQueryDTO;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrValueQueryDTO;
import com.yelink.dfs.open.v2.material.vo.AuxiliaryAttrVO;
import com.yelink.dfs.open.v2.material.vo.AuxiliaryAttrValueVO;
import com.yelink.dfs.service.product.AuxiliaryAttrService;
import com.yelink.dfs.service.product.AuxiliaryAttrValueService;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhuang
 * @description 物料属性
 * @Date 2021/4/14
 */
@Tag(name = "工艺中心/V2/特征参数和特征值接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/auxiliary/attr")
public class AuxiliaryAttrOpenV2Controller extends BaseController {

    private AuxiliaryAttrService auxiliaryAttrService;
    private AuxiliaryAttrValueService auxiliaryAttrValueService;

    /**
     * 分页查询特征参数列表
     *
     * @param
     * @return
     */
    @Operation(summary = "分页查询特征参数列表", description = "分页查询特征参数列表")
    @PostMapping("/list")
    public Result<PageResult<AuxiliaryAttrVO>> getList(@RequestBody AuxiliaryAttrQueryDTO dto) {
        Page<AuxiliaryAttrEntity> page = auxiliaryAttrService.getList2(dto);
        return Result.success(page, AuxiliaryAttrVO.class);
    }

    /**
     * 分页查询特征值列表
     *
     * @param
     * @return
     */
    @Operation(summary = "分页查询特征值列表", description = "分页查询特征值列表")
    @PostMapping("/value/list")
    public Result<PageResult<AuxiliaryAttrValueVO>> getList(@RequestBody AuxiliaryAttrValueQueryDTO dto) {
        Page<AuxiliaryAttrValueEntity> page = auxiliaryAttrValueService.getList2(dto);
        return Result.success(page, AuxiliaryAttrValueVO.class);
    }

}
