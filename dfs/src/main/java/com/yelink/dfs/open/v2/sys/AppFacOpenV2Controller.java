package com.yelink.dfs.open.v2.sys;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacResultDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppLineSelectDTO;
import com.yelink.dfs.open.v2.sys.dto.AppFacSelectV2DTO;
import com.yelink.dfs.open.v2.sys.dto.AppLineSelectV2DTO;
import com.yelink.dfs.open.v2.sys.vo.AppLineResultVO;
import com.yelink.dfs.service.sys.AppFacService;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 工位机关联工位接口
 *
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/app")
@Tag(name = "工作中心/V2/工位机关联工位接口")
public class AppFacOpenV2Controller extends BaseController {

    private AppFacService appFacService;

    /**
     * 获取小程序对应的产线列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取小程序对应的产线列表")
    @PostMapping("/list/line/by/fac")
    public Result<List<AppLineResultVO>> selectProductionLine(@RequestBody @Validated AppLineSelectV2DTO dto) {
        return Result.success(appFacService.selectProductionLine(JacksonUtil.convertObject(dto, AppLineSelectDTO.class)), AppLineResultVO.class);
    }

    /**
     * 获取小程序对应的产线下工位列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取小程序对应的产线下工位列表")
    @PostMapping("/list/fac")
    public Result<List<AppFacResultDTO>> listFac(@RequestBody @Validated AppFacSelectV2DTO dto) {
        return Result.success(appFacService.listFac(dto.getAppId(), dto.getLineId(), dto.getWorkOrderNumber()));
    }

}
