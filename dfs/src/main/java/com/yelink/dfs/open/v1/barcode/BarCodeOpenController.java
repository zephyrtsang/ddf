package com.yelink.dfs.open.v1.barcode;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.code.dto.BarCodeSelectDTO;
import com.yelink.dfs.open.v1.barcode.dto.BarCodeDetailDTO;
import com.yelink.dfs.open.v1.barcode.dto.BarCodeSimpleDTO;
import com.yelink.dfs.open.v1.barcode.dto.GenerateAndInsertBarCodeDTO;
import com.yelink.dfs.open.v1.barcode.dto.InsertBarCodeDTO;
import com.yelink.dfs.open.v1.barcode.dto.UpdateBarCodeDTO;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @description 批次管理
 * @Date 2021/05/24
 */
@Tag(name = "标识中心/V1/批次管理接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/bar/code")
public class BarCodeOpenController extends BaseController {

    private BarCodeService barCodeService;

    /**
     * 批号列表
     *
     * @return
     */
    @Operation(summary = "批号列表")
    @PostMapping("/list")
    public Result<PageResult<BarCodeSimpleDTO>> getList(@RequestBody BarCodeSelectDTO barCodeSelectDTO) {
        Page<BarCodeEntity> page = barCodeService.getList(barCodeSelectDTO);
        return Result.covertPageSuccess(page, BarCodeEntity::convertToDto);
    }

    /**
     * 在已知批次号的情况下新增批次
     *
     * @param barCodeInsertDTOS 批次新增对象
     * @return
     */
    @Operation(summary = "在已知批次号的情况下新增批次")
    @PostMapping("/batch/add")
    @OpLog(
            module = "批次管理",
            opType = OperationType.ADD,
            objectId = "#{relateNumber}",
            objectType = "#{moduleType}",
            detail = "新增了批次号为#{barCode}的批次"
    )
    public Result batchAddBarCode(@RequestBody List<InsertBarCodeDTO> barCodeInsertDTOS) {
        barCodeService.batchAddBarCode(barCodeInsertDTOS, getUsername());
        return Result.success(barCodeInsertDTOS);
    }

    /**
     * 根据编码规则生成并新增批次
     *
     * @param dto
     * @return
     */
    @PostMapping("/add")
    @Operation(summary = "根据编码规则生成并新增批次", description = """
            返回状态码说明：
            7032：批次关联单号不能为空
            7033：批次关联物料编号不能为空
            7100：物料不是按批次管理物料，不能新增批次
            7101：批量新增时，编码规则需要存在自动生成序号""")
    public Result<Integer> addBarCodeByRuleCode(@RequestBody GenerateAndInsertBarCodeDTO dto) {
        BarCodeEntity entity = JSON.parseObject(JSON.toJSONString(dto), BarCodeEntity.class);
        entity.setCreateTime(new Date());
        entity.setCheckTimesNeedAddOne(false);
        // 在主线程中获取请求上下文（用于异步方法中记录操作日志）
        com.yelink.oplog.context.RequestContextHelper.RequestContext context =
                com.yelink.oplog.context.RequestContextHelper.getCurrentContext();
        barCodeService.generateAndAddBarCode(entity, context);
        return Result.success(entity.getBarCodeId());
    }

    /**
     * 更新批次
     *
     * @param entity
     * @return
     */
    @Operation(summary = "更新批次", description = "返回状态码说明：\n" +
            "7070：批次不存在" +
            "7028：批次已被使用" +
            "7090：该批次已被拆分，不可使用")
    @PutMapping("/update")
    public Result updateBarCode(@RequestBody UpdateBarCodeDTO entity) {
        entity.setUpdateBy(getUsername());
        entity.setUpdateTime(new Date());
        BarCodeEntity barCodeEntity = JacksonUtil.convertObject(entity, BarCodeEntity.class);
        return Result.success(barCodeService.updateBarCode(barCodeEntity));
    }

    /**
     * 批量更新批次
     *
     * @param barCodeUpdateDTOS 批次更新对象
     * @return
     */
    @Operation(summary = "批量更新批次", description = "返回状态码说明：\n" +
            "7070：批次不存在" +
            "7028：批次已被使用" +
            "7090：该批次已被拆分，不可使用")
    @PutMapping("/batch/update")
    @OpLog(
            module = "批次管理",
            opType = OperationType.UPDATE,
            objectId = "#{relateNumber}",
            objectType = "#{moduleType}",
            detail = "更新了批次号为#{relateNumber}的批次"
    )
    public Result batchUpdateBarCode(@RequestBody List<UpdateBarCodeDTO> barCodeUpdateDTOS) {
        barCodeService.batchUpdateBarCode(barCodeUpdateDTOS, getUsername());
        return Result.success();
    }

    /**
     * 删除批次
     *
     * @param barCodeDetailDTO
     * @return
     */
    @Operation(summary = "删除批次", description = "返回状态码说明：\n" +
            "7028：批次已被使用" +
            "7090：该批次已被拆分，不可使用")
    @DeleteMapping("/remove")
    public Result removeBarCode(@RequestBody BarCodeDetailDTO barCodeDetailDTO) {
        BarCodeEntity barCodeEntity = barCodeService.lambdaQuery().eq(BarCodeEntity::getBarCode, barCodeDetailDTO.getBarCode()).one();
        if (barCodeEntity != null) {
            barCodeService.removeBarCode(barCodeEntity.getBarCodeId());
        }
        return Result.success();
    }

    /**
     * 删除批次
     *
     * @param barCodeId
     * @return
     */
    @Parameter(name = "barCodeId", description = "批次id", required = true)
    @Operation(summary = "删除批次", description = "返回状态码说明：\n" +
            "7028：批次已被使用" +
            "7090：该批次已被拆分，不可使用")
    @DeleteMapping("/remove/{barCodeId}")
    public Result removeBarCode(@PathVariable Integer barCodeId) {
        barCodeService.removeBarCode(barCodeId);
        return Result.success();
    }

    /**
     * 通过条件删除批次
     *
     * @param barCodeSelectDTO
     * @return
     */
    @Operation(summary = "删除批次", description = "返回状态码说明：\n" +
            "7028：批次已被使用" +
            "7090：该批次已被拆分，不可使用")
    @PostMapping("/delete/by/code")
    public Result deleteByCode(@RequestBody BarCodeSelectDTO barCodeSelectDTO) {
        barCodeService.deleteByCode(barCodeSelectDTO);
        return Result.success();
    }

    /**
     * 查询批次详情
     *
     * @param barCodeId
     * @return
     */
    @Parameter(name = "barCodeId", description = "批次id", required = true)
    @Operation(summary = "查询批次详情")
    @GetMapping("/detail/{barCodeId}")
    public Result<BarCodeSimpleDTO> getDetail(@PathVariable Integer barCodeId) {
        BarCodeEntity detail = barCodeService.getDetail(barCodeId);
        BarCodeSimpleDTO simpleDTO = JSON.parseObject(JSON.toJSONString(detail), BarCodeSimpleDTO.class);
        return Result.success(simpleDTO);
    }

    /**
     * 查询批次信息
     *
     * @param
     * @return
     */
    @Operation(summary = "查询批次信息")
    @PostMapping("/detail")
    public Result<BarCodeSimpleDTO> getDetail(@RequestBody BarCodeDetailDTO barCodeDetailDTO) {
        BarCodeSimpleDTO detail = barCodeService.getSimpleDetail(barCodeDetailDTO.getBarCode());
        return Result.success(detail);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            barCode.add：新增批次
            barCode.update：更新批次
            barCode.delete：删除批次
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增批次", description = "barCode.add"),
                    @Parameter(name = "更新批次", description = "barCode.update"),
                    @Parameter(name = "删除批次", description = "barCode.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<BarCodeEntity>> message() {
        return KafkaMessageResult.success();
    }
}
