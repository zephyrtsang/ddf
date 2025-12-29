package com.yelink.dfs.open.v1.craft;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.product.DataTypeEnum;
import com.yelink.dfs.constant.product.ProcedureInspectStateEnum;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.ProcedureInspectDTO;
import com.yelink.dfs.open.v1.craft.dto.ProcedureInspectParam;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionAddDTO;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionEditDTO;
import com.yelink.dfs.service.product.ProcedureInspectionService;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author yangyang
 * @Date 2022/5/6 11:43
 */
@Tag(name = "工艺中心/V1/工序检验项接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/procedure/inspect")
public class ProcedureInspectionOpenController extends BaseController {

    private ProcedureInspectionService procedureInspectionService;

    /**
     * 查询工序检验项列表(模糊查询)
     *
     * @return
     */

    @Operation(summary = "查询工序检验项列表(模糊查询)", description = "查询工序检验项列表(模糊查询)")
    @GetMapping("/list")
    public Result<PageResult<ProcedureInspectionEntity>> getList(ProcedureInspectDTO procedureInspectDTO) {
        Page<ProcedureInspectionEntity> page = procedureInspectionService.getList(procedureInspectDTO);
        return Result.success(page);
    }

    /**
     * 新增工序检验项
     *
     * @param procedureInspectionAddDTO
     * @return
     */
    @Operation(summary = "新增工序检验项", description = "新增工序检验项")
    @PostMapping("/add")
    public Result addProcedureInspection(@RequestBody ProcedureInspectionAddDTO procedureInspectionAddDTO) {
        ProcedureInspectionEntity entity = JacksonUtil.convertObject(procedureInspectionAddDTO, ProcedureInspectionEntity.class);
        entity.setCreateTime(new Date());
        procedureInspectionService.saveProcedureInspection(entity);
        return Result.success();
    }


    /**
     * 修改工序检验项
     *
     * @param procedureInspectionEditDTO
     * @return
     */
    @Operation(summary = "修改工序检验项", description = "修改工序检验项")
    @PostMapping("/update")
    public Result updateProcedureInspection(@RequestBody ProcedureInspectionEditDTO procedureInspectionEditDTO) {
        ProcedureInspectionEntity entity = JacksonUtil.convertObject(procedureInspectionEditDTO, ProcedureInspectionEntity.class);
        entity.setUpdateTime(new Date());
        procedureInspectionService.updateProcedureInspection(entity);
        return Result.success();
    }


    /**
     * 删除工序检验项
     *
     * @param id
     * @returnq
     */
    @Parameters({
            @Parameter(name = "id", description = "id")
    })
    @Operation(summary = "删除工序检验项", description = "删除工序检验项")
    @DeleteMapping("/remove/{id}")
    public Result<ProcedureInspectionEntity> removeProcedureInspection(@PathVariable Integer id) {
        ProcedureInspectionEntity qualityInspectionSchemeEntity = procedureInspectionService.removeProcedureInspectionById(id);
        return Result.success(qualityInspectionSchemeEntity);
    }


    /**
     * 查询工序检验项详情
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "id")
    })
    @Operation(summary = "查询工序检验项详情", description = "查询工序检验项详情")
    @GetMapping("/detail/{id}")
    public Result<ProcedureInspectionEntity> getSchemeDetail(@PathVariable Integer id) {
        ProcedureInspectionEntity entity = procedureInspectionService.getProcedureInspectionDetail(id);
        return Result.success(entity);
    }

    /**
     * 查询工序检验项详情
     *
     * @return
     */
    @Operation(summary = "查询工序检验项详情", description = "查询工序检验项详情")
    @PostMapping("/detail")
    public Result<ProcedureInspectionEntity> getSchemeDetail(@RequestBody ProcedureInspectParam param) {
        ProcedureInspectionEntity inspectionEntity = procedureInspectionService.lambdaQuery().eq(ProcedureInspectionEntity::getInspectionCode, param.getInspectionCode()).one();
        if (Objects.isNull(inspectionEntity)) {
            return Result.success();
        }
        ProcedureInspectionEntity entity = procedureInspectionService.getProcedureInspectionDetail(inspectionEntity.getId());
        return Result.success(entity);
    }

    /**
     * 查询状态
     *
     * @retur
     */
    @Operation(summary = "查询状态", description = "查询状态")
    @GetMapping("/state")
    public Result<List<CompatorStateEnumDTO>> getState() {
        List<CompatorStateEnumDTO> list = Arrays.stream(ProcedureInspectStateEnum.values())
                .map(procedureInspectStateEnum -> CompatorStateEnumDTO.builder()
                        .code(procedureInspectStateEnum.getFieldEname())
                        .name(procedureInspectStateEnum.getFieldName())
                        .build()).collect(Collectors.toList());
        return Result.success(list);
    }

    /**
     * 查询数据类型
     *
     * @retur
     */
    @Operation(summary = "查询数据类型", description = "查询数据类型")
    @GetMapping("/data/type")
    public Result<List<CompatorStateEnumDTO>> getDataType() {
        List<CompatorStateEnumDTO> list = Arrays.stream(DataTypeEnum.values())
                .map(procedureInspectDataTypeEnum -> CompatorStateEnumDTO.builder()
                        .code(procedureInspectDataTypeEnum.getFieldEname())
                        .name(procedureInspectDataTypeEnum.getFieldName())
                        .build()).collect(Collectors.toList());
        return Result.success(list);
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            procedureInspection.add：新增工序检验
            procedureInspection.delete：删除工序检验
            procedureInspection.update：修改工序检验""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增工序检验", description = "procedureInspection.add"),
                    @Parameter(name = "删除工序检验", description = "procedureInspection.update"),
                    @Parameter(name = "修改工序检验", description = "procedureInspection.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<ProcedureInspectionEntity>> message() {
        return KafkaMessageResult.success();
    }
}
