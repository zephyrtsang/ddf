package com.yelink.dfs.open.v1.material;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.material.dto.SkuDetailDTO;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhuang
 * @description 物料sku
 * @Date 2021/4/14
 */
@Tag(name = "工艺中心/V1/sku接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/sku")
public class SkuOpenController extends BaseController {

    private SkuService skuService;

    /**
     * 查询sku列表
     *
     * @param skuDetailDTO
     * @return
     */
    @PostMapping("/list")
    @Operation(summary = "查询sku列表", description = "查询sku列表")
    public Result<List<SkuEntity>> getSkuList(@RequestBody SkuDetailDTO skuDetailDTO) {
        List<SkuEntity> list = skuService.getSkuList(skuDetailDTO);
        return Result.success(list);
    }

}
