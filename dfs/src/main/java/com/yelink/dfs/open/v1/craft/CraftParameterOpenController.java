package com.yelink.dfs.open.v1.craft;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.ProcedureDeviceTargetReferenceEntity;
import com.yelink.dfs.service.product.ProcedureDeviceTargetReferenceService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Chensn
 * @Date 2022/5/6 11:43
 */
@Tag(name = "工艺中心/V1/工艺参数接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/craft/parameter")
public class CraftParameterOpenController extends BaseController {

    protected ProcedureDeviceTargetReferenceService procedureDeviceTargetReferenceService;

    /**
     * 查询工艺工序设备参数
     *
     * @param craftId       工艺id
     * @param procedureId   工艺工序id
     * @param deviceModelId 设备id
     * @return
     */
    @Parameters({
            @Parameter(name = "craftId", description = "工艺id"),
            @Parameter(name = "procedureId", description = "工艺工序id"),
            @Parameter(name = "deviceModelId", description = "设备id")
    })
    @Operation(summary = "查询工艺工序设备参数")
    @GetMapping("/get/device/parameter")
    public Result getDetailByCode(@RequestParam(value = "craftId", required = false) Integer craftId,
                                  @RequestParam(value = "procedureId", required = false) Integer procedureId,
                                  @RequestParam(value = "deviceModelId", required = false) Integer deviceModelId) {
        List<ProcedureDeviceTargetReferenceEntity> entity = procedureDeviceTargetReferenceService.getProcessEquipmentParameters(craftId, procedureId, deviceModelId);
        return Result.success(entity);
    }
}
