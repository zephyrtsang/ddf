package com.yelink.dfs.open.v2.defect;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.filter.search.impl.DefectSchemeSearchHandler;
import com.yelink.dfs.open.v2.defect.dto.DefectSchemeDetailQueryDTO;
import com.yelink.dfs.open.v2.defect.dto.DefectSchemeQueryDTO;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.vo.DefectSchemeVO;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/defect")
@Tag(name = "工作中心/V2/质检方案接口")
public class DefectSchemeOpenV2Controller extends BaseController {

    private DefectSchemeSearchHandler defectSchemeSearchHandler;
    private DefectSchemeService defectSchemeService;

    @Operation(summary = "查询质检方案详情")
    @PostMapping("/detail")
    public Result<DefectSchemeVO> detail(@RequestBody DefectSchemeDetailQueryDTO dto) {
        DefectSchemeVO vo = defectSchemeService.detail(dto);
        return Result.success(vo);
    }

    @Operation(summary = "查询质检方案列表")
    @PostMapping("/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<DefectSchemeVO>> list(@RequestBody DefectSchemeQueryDTO dto) {
        WebPageResult<DefectSchemeVO> result = defectSchemeSearchHandler.webSearchRead(dto);
        return com.yelink.filter.domain.Result.success(result);
    }
}
