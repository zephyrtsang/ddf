package com.yelink.dfs.open.v2.label;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.label.dto.LabelPrintSelectDTO;
import com.yelink.dfs.open.v2.label.dto.LabelQueryDTO;
import com.yelink.dfs.open.v2.label.vo.LabelPrintDTO;
import com.yelink.dfs.open.v2.label.vo.LabelVO;
import com.yelink.dfs.service.barcode.LabelService;
import com.yelink.dfscommon.entity.dfs.barcode.LabelEntity;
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
 * @author zhuangwq
 * @description 标签规则接口V2
 * @Date 2022/12/2
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/bar/code/rules")
@Tag(name = "配置中心/V2/标签规则接口")
public class LabelOpenV2Controller extends BaseController {

    private LabelService labelService;

    /**
     * 查询标签模板列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询标签模板列表", description = "查询标签模板列表")
    @PostMapping("/list")
    public Result<PageResult<LabelVO>> list(@RequestBody LabelQueryDTO dto) {
        Page<LabelEntity> page = labelService.getList(dto);
        return Result.success(page, LabelVO.class);
    }

    /**
     * 转换成打印机识别的标签模板
     *
     * @param dto
     * @return
     */
    @Operation(summary = "转换成打印机识别的标签模板", description = """
            仅转换为打印机识别的模板对象，该接口不进行实际业务数据处理
            返回状态码说明：
            10601：没有找到对应的标签规则""")
    @PostMapping("/convert/printer/template")
    public Result<LabelPrintDTO> convertPrinterTemplate(@RequestBody LabelPrintSelectDTO dto) {
        LabelPrintDTO printDTO = labelService.convertPrinterTemplate(dto);
        return Result.success(printDTO);
    }
}
