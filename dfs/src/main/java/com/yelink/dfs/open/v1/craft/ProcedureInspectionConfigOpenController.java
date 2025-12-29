package com.yelink.dfs.open.v1.craft;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.InspectCompareDTO;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionConfigAddDTO;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionConfigEditDTO;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionConfigSelectDTO;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Date 2022/5/6 11:43
 */
@Tag(name = "工艺中心/V1/工艺工序检验项配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/procedure/inspect/config")
public class ProcedureInspectionConfigOpenController extends BaseController {


    private ProcedureInspectionConfigService procedureInspectionConfigService;

    /**
     * 获取工艺工序的检项列表
     *
     * @return
     */
    @Operation(summary = "获取工艺工序的检项列表", description = "获取工艺工序的检项列表")
    @PostMapping("/list")
    public ResponseData getList(@RequestBody ProcedureInspectionConfigSelectDTO selectDTO) {
        return ResponseData.success(procedureInspectionConfigService.getList(selectDTO));
    }

    /**
     * 查询未添加到工艺工序检验项的检查项定义列表
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id")
    })
    @Operation(summary = "查询未添加到工艺工序检验项的检查项定义列表", description = "查询未添加到工艺工序检验项的检查项定义列表")
    @GetMapping("/list")
    public ResponseData getList(@RequestParam(value = "craftProcedureId") Integer craftProcedureId) {
        List<ProcedureInspectionEntity> list = procedureInspectionConfigService.getList(craftProcedureId);
        return ResponseData.success(list);
    }

    /**
     * 查询数据类型获取比较符号
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "dataType", description = "数据类型")
    })
    @Operation(summary = "获取数据类型获取比较符号", description = "获取数据类型获取比较符号")
    @GetMapping("/type/{dataType}")
    public ResponseData getTypeList(@PathVariable String dataType) {
        List<InspectCompareDTO> list = procedureInspectionConfigService.getTypeList(dataType);
        return success(list);
    }

    /**
     * 新增工序检验配置
     *
     * @param procedureInspectionConfigAddDTO
     * @return
     */
    @Operation(summary = "新增工序检验配置", description = "新增工序检验配置")
    @PostMapping("/add")
    public ResponseData addProcedureInspectionConfig(@RequestBody ProcedureInspectionConfigAddDTO procedureInspectionConfigAddDTO) {
        ProcedureInspectionConfigEntity entity = JacksonUtil.convertObject(procedureInspectionConfigAddDTO, ProcedureInspectionConfigEntity.class);
        entity.setCreateTime(new Date());
        procedureInspectionConfigService.saveProcedureInspectionConfig(entity);
        return ResponseData.success();
    }


    /**
     * 修改工序检验配置
     *
     * @param procedureInspectionConfigEditDTO
     * @return
     */
    @Operation(summary = "修改工序检验配置", description = "修改工序检验配置")
    @PostMapping("/update")
    public ResponseData updateProcedureInspectionConfig(@RequestBody ProcedureInspectionConfigEditDTO procedureInspectionConfigEditDTO) {
        ProcedureInspectionConfigEntity entity =  JacksonUtil.convertObject(procedureInspectionConfigEditDTO, ProcedureInspectionConfigEntity.class);
        entity.setUpdateBy(getUsername());
        entity.setUpdateTime(new Date());
        procedureInspectionConfigService.updateProcedureInspectionConfig(entity);
        return success();
    }


    /**
     * 删除工序检验配置
     *
     * @param id
     * @returnq
     */
    @Parameters({
            @Parameter(name = "id", description = "")
    })
    @Operation(summary = "删除工序检验配置", description = "删除工序检验配置")
    @DeleteMapping("/remove/{id}")
    public ResponseData removeProcedureInspectionConfig(@PathVariable Integer id) {
        return success(procedureInspectionConfigService.removeById(id));
    }


    /**
     * 获取布尔类型的下拉接口
     *
     * @retur
     */
    @Operation(summary = "查询布尔类型的下拉接口", description = "查询布尔类型的下拉接口")
    @GetMapping("/boolean/data")
    public ResponseData getBooleanList() {
        List<CompatorStateEnumDTO> booleanList = procedureInspectionConfigService.getBooleanList();
        return success(booleanList);
    }


    /**
     * 获取工序检验配置的详情
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "")
    })
    @Operation(summary = "查询工序检验配置的详情", description = "查询工序检验配置的详情")
    @GetMapping("/detail/{id}")
    public ResponseData getDetail(@PathVariable Integer id) {
        ProcedureInspectionConfigEntity entity = procedureInspectionConfigService.getProcedureInspectionConfigDetail(id);
        return success(entity);
    }

}
