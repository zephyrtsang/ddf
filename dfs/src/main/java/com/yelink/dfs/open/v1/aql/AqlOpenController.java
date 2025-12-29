package com.yelink.dfs.open.v1.aql;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.aql.dto.AqlAcReDTO;
import com.yelink.dfs.service.aql.AqlService;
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


/**
 * @Description: AQL对外接口
 * @Author: Chensn
 * @Date: 2023/05/31
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/aql")
@Tag(name = "配置中心/V1/AQL接口")
public class AqlOpenController extends BaseController {

    private AqlService aqlService;

    /**
     * 根据AQL标准表判断是否通过
     *
     * @param scopeNum        批次数量
     * @param unqualified     产品检测不良数 (如果不填 只返回AQL表的ac、re值)
     * @param inspectionLevel 检查水平枚举（s1、s2、s3、s4、g1、g2、g3）defaultValue = "g2"
     * @param aqlValue        AQL参考值枚举（0.01~1000）defaultValue = "1.0"
     * @param type            方案标准类型 0-正常 1-加严 2-放宽 defaultValue = "0"
     * @return
     */
    @Parameters({
            @Parameter(name = "scopeNum", description = "批次数量"),
            @Parameter(name = "unqualified", description = "产品检测不良数 (可选值,不填则只返回Ac、Re值)"),
            @Parameter(name = "inspectionLevel", description = "检查水平（s1、s2、s3、s4、g1、g2、g3）"),
            @Parameter(name = "aqlValue", description = "AQL值（0.01~1000）"),
            @Parameter(name = "type", description = "方案标准类型 0-正常 1-加严 2-放宽"),
//            @Parameter(name = "batch", description = "采样批次 1-一次 2-二次 3-多次")
    })
    @Operation(summary = "根据AQL标准表获取AC、RE值", description  = "根据AQL标准表获取AC、RE值")
    @GetMapping("/judge/pass")
    public Result<AqlAcReDTO> getTargetValue(@RequestParam(value = "scopeNum") Integer scopeNum,
                                             @RequestParam(value = "unqualified", required = false) Integer unqualified,
                                             @RequestParam(value = "inspectionLevel", defaultValue = "g2") String inspectionLevel,
                                             @RequestParam(value = "aqlValue", defaultValue = "1.0") Double aqlValue,
                                             @RequestParam(value = "type", defaultValue = "0") Integer type,
                                             @RequestParam(value = "batch", defaultValue = "1") Integer batch) {
        return Result.success(aqlService.judgePass(scopeNum, unqualified, inspectionLevel, aqlValue, type, batch));
    }

}
