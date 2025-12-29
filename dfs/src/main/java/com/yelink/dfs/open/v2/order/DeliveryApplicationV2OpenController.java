package com.yelink.dfs.open.v2.order;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationAddReturnVO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialVO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationVO;
import com.yelink.dfscommon.api.ams.DeliveryApplicationOrderInterface;
import com.yelink.dfscommon.dto.dfs.BatchDeleteOrderDTO;
import com.yelink.dfscommon.dto.dfs.BatchDeleteOrderMaterialDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationAddDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationMaterialAddDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationMaterialUpdateDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationQueryDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationV2SelectDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationV2UpdateDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/5/7 17:52
 */
@Tag(name = "任务中心/V2/销售出货单接口V2")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/delivery/application")
@Validated
public class DeliveryApplicationV2OpenController extends BaseController {

    private DeliveryApplicationOrderInterface deliveryApplicationOrderInterface;


    /**
     * 批量新增基础信息
     */
    @Operation(summary = "批量新增销售出货基础信息")
    @PostMapping("/batch/add")
    public Result<List<DeliveryApplicationAddReturnVO>> batchAdd(@RequestBody @Valid List<DeliveryApplicationAddDTO> orderAdds) {
        return Result.success(deliveryApplicationOrderInterface.batchAdd(orderAdds));
    }

    /**
     * 批量更新基础信息
     */
    @Operation(summary = "批量更新基础信息")
    @PostMapping("/batch/update")
    public Result batchUpdate(@RequestBody @Valid List<DeliveryApplicationV2UpdateDTO> orderUpdates) {
        Result.success(deliveryApplicationOrderInterface.batchUpdate(orderUpdates));
        return Result.success();
    }



    /**
     * 批量删除单据信息
     */
    @Operation(summary = "批量删除单据信息")
    @DeleteMapping("/batch/delete")
    public Result batchDelete(@RequestBody BatchDeleteOrderDTO batchDeleteOrderDTO) {
        deliveryApplicationOrderInterface.batchDelete(batchDeleteOrderDTO);
        return Result.success();
    }


    /**
     * 查询基础信息
     */
    @Operation(summary = "查询销售出货列表")
    @PostMapping("/list")
    public Result<PageResult<DeliveryApplicationVO>> list(@RequestBody DeliveryApplicationQueryDTO queryDTO) {
        return Result.success(deliveryApplicationOrderInterface.list(queryDTO));
    }


    /**
     * 查询详情基础信息
     */
    @Operation(summary = "查询销售出货详情")
    @PostMapping("/detail")
    public Result<DeliveryApplicationVO> detail(@RequestBody DeliveryApplicationV2SelectDTO orderDetailSelectDTO) {
        return Result.success(deliveryApplicationOrderInterface.detail(orderDetailSelectDTO));
    }

    /**
     * 新增物料行信息
     */
    @Operation(summary = "新增物料行信息")
    @PostMapping("/materials/batch/add")
    public Result<List<Integer>> materialsBatchAdd(@RequestBody @Valid List<DeliveryApplicationMaterialAddDTO> orderMaterialAddDTOS) {
        return Result.success(deliveryApplicationOrderInterface.materialsBatchAdd(orderMaterialAddDTOS));
    }

    /**
     * 更新物料行信息
     */
    @Operation(summary = "更新物料行信息")
    @PostMapping("/materials/batch/update")
    public Result materialsBatchUpdate(@RequestBody @Valid List<DeliveryApplicationMaterialUpdateDTO> orderMaterialUpdateDTOS) {
        deliveryApplicationOrderInterface.materialsBatchUpdate(orderMaterialUpdateDTOS);
        return Result.success();
    }
    /**
     * 删除物料行信息
     */
    @Operation(summary = "删除物料行信息")
    @DeleteMapping("/materials/batch/delete")
    public Result materialsBatchDelete(@RequestBody @Valid List<BatchDeleteOrderMaterialDTO> batchDeleteOrderMaterialDTOS) {
        deliveryApplicationOrderInterface.materialsBatchDelete(batchDeleteOrderMaterialDTOS);
        return Result.success();
    }
    /**
     * 物料行查询
     */
    @Operation(summary = "查询销售出货物料列表")
    @PostMapping("/materials/list")
    public Result<PageResult<DeliveryApplicationMaterialVO>> materialsList(@RequestBody DeliveryApplicationQueryDTO queryDTO) {
        return Result.success(deliveryApplicationOrderInterface.materialsList(queryDTO));
    }


    /**
     * 同步接口
     */
    @Operation(summary = "同步接口")
    @PostMapping("/upsert")
    public Result upsert(@RequestBody @Valid List<DeliveryApplicationAddDTO> orderAdds) {
        deliveryApplicationOrderInterface.upsert(orderAdds);
        return Result.success();
    }
    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_value_chain
            kafka消息method参数说明：
            deliveryApplication.add：新增出货申请单
            deliveryApplication.update：修改出货申请单
            deliveryApplication.delete：删除出货申请单
            deliveryApplication.statusChange：出货申请单状态变更
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_value_chain"),
                    @Parameter(name = "新增出货申请单", description = "deliveryApplication.add"),
                    @Parameter(name = "修改出货申请单", description = "deliveryApplication.update"),
                    @Parameter(name = "删除出货申请单", description = "deliveryApplication.delete"),
                    @Parameter(name = "出货申请单状态变更", description = "deliveryApplication.statusChange")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<DeliveryApplicationEntity>> message() {
        return KafkaMessageResult.success();
    }


}
