package com.yelink.dfs.open.v1.order;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.entity.stock.StockDeliveryEntity;
import com.yelink.dfs.entity.stock.dto.StockDeliveryDTO;
import com.yelink.dfs.open.v1.order.dto.StockDeliveryDetailDTO;
import com.yelink.dfs.open.v1.order.dto.StockDeliveryInsertDTO;
import com.yelink.dfs.open.v1.order.dto.StockDeliveryReturnDTO;
import com.yelink.dfs.open.v1.order.dto.StockDeliveryUpdateDTO;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.stock.StockDeliveryService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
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
 * 发货单对外接口
 *
 * @author yejiarun
 * @date 2021/5/7 17:52
 */
@Tag(name = "任务中心/V1/发货单接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/stocks/delivery")
public class StockDeliveryOpenController extends BaseController {
    
    private StockDeliveryService deliveryService;
    private CodeFactory codeFactory;
    private WorkPropertise workPropertise;
    
    /**
     * 查询所有发货单
     *
     * @param stockDeliveryDTO
     * @return
     */
    @Operation(summary = "查询所有发货单", hidden = true)
    @PostMapping("/list")
    public Result<PageResult<StockDeliveryReturnDTO>> getList(@RequestBody StockDeliveryDTO stockDeliveryDTO) {
        Page<StockDeliveryEntity> page = deliveryService.getSimpleList(stockDeliveryDTO);
        return Result.covertPageSuccess(page, StockDeliveryEntity::convertToDto);
    }
    
    /**
     * 创建发货单
     *
     * @return
     */
    @Operation(summary = "创建发货单", hidden = true)
    @PostMapping("/create")
    public Result<Integer> createSendOrder(@RequestBody @Validated({StockDeliveryInsertDTO.Insert.class}) StockDeliveryInsertDTO insertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        insertDTO.setCreateTime(new Date());
        //生成出货单号
        String orderNumber = StringUtils.isNotEmpty(insertDTO.getSendNumber()) ? insertDTO.getSendNumber() : codeFactory.getOrderNumber(workPropertise.getStockDeliveryHeader());
        checkNumberBeforeSet(orderNumber);
        insertDTO.setSendNumber(orderNumber);
        // 将对外接口的参数转换成系统中需要的参数
        StockDeliveryEntity entity = JSON.parseObject(JSON.toJSONString(insertDTO), StockDeliveryEntity.class);
        deliveryService.createSendOrder(entity);
        return Result.success(entity.getDeliveryId());
    }
    
    /**
     * 创建生效的发货单
     *
     * @return
     */
    @Operation(summary = "创建生效的发货单", description = "返回状态码说明：\n" +
            "7013：未找到该出入库单号\n" +
            "7008：流程已结束，不可修改\n" +
            "7009：状态修改不符合流程，请重新选择", hidden = true)
    @PostMapping("/create/released")
    public Result<Integer> createReleasedSendOrder(@RequestBody @Validated({StockDeliveryInsertDTO.Insert.class}) StockDeliveryInsertDTO insertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        //生成出货单号
        String orderNumber = StringUtils.isNotEmpty(insertDTO.getSendNumber()) ? insertDTO.getSendNumber() : codeFactory.getOrderNumber(workPropertise.getStockDeliveryHeader());
        checkNumberBeforeSet(orderNumber);
        insertDTO.setSendNumber(orderNumber);
        insertDTO.setCreateTime(new Date());
        insertDTO.setUpdateTime(new Date());
        // 将对外接口的参数转换成系统中需要的参数
        StockDeliveryEntity entity = JSON.parseObject(JSON.toJSONString(insertDTO), StockDeliveryEntity.class);
        deliveryService.createReleasedSendOrder(entity);
        return Result.success(entity.getDeliveryId());
    }
    
    /**
     * 校验生成的单号是否重复
     *
     * @param orderNumber
     */
    private void checkNumberBeforeSet(String orderNumber) {
        List<StockDeliveryEntity> list = deliveryService.lambdaQuery().eq(StockDeliveryEntity::getSendNumber, orderNumber).list();
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.STOCK_ORDER_NUMBER_EXIST);
        }
    }
    
    /**
     * 修改发货单
     *
     * @param updateDTO
     * @return
     */
    @Operation(summary = "修改发货单", description = "返回状态码说明：\n" +
            "7013：未找到该出入库单号\n" +
            "7008：流程已结束，不可修改\n" +
            "7009：状态修改不符合流程，请重新选择", hidden = true)
    @PutMapping("/update")
    public Result updateSendOrder(@RequestBody @Validated({StockDeliveryUpdateDTO.Insert.class}) StockDeliveryUpdateDTO updateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        updateDTO.setUpdateTime(new Date());
        // 将对外接口的参数转换成系统中需要的参数
        StockDeliveryEntity entity = JSON.parseObject(JSON.toJSONString(updateDTO), StockDeliveryEntity.class);
        deliveryService.checkStateBeforeUpdate(entity);
        return Result.success();
    }
    
    /**
     * 删除发货单
     *
     * @param deliveryId
     * @return
     */
    @Parameter(name = "deliveryId", required = true, description = "发货单id", hidden = true)
    @Operation(summary = "删除发货单", description = "返回状态码说明：\n" +
            "7011：未找到该出入库单号")
    @DeleteMapping("/delete/{deliveryId}")
    public Result deleteSendOrder(@PathVariable Integer deliveryId) {
        deliveryService.deleteSendOrder(deliveryId);
        return Result.success();
    }
    
    /**
     * 通过id查询发货单详情
     *
     * @param deliveryId
     * @return
     */
    @Parameter(name = "deliveryId", required = true, description = "发货单id", hidden = true)
    @Operation(summary = "通过id查询发货单详情")
    @GetMapping("/detail/{deliveryId}")
    public Result getSendOrderDetail(@PathVariable Integer deliveryId) {
        StockDeliveryEntity entity = deliveryService.getSendOrderDetail(deliveryId);
        return Result.success(entity);
    }
    
    /**
     * 通过发货单号查询发货单详情
     *
     * @param dto
     * @return
     */
    @Operation(summary = "通过发货单号查询发货单详情", hidden = true)
    @PostMapping("/detail/code")
    public Result<StockDeliveryEntity> getSendOrderDetailByCode(@RequestBody StockDeliveryDetailDTO dto) {
        StockDeliveryEntity stockDeliveryEntity = deliveryService.lambdaQuery().eq(StockDeliveryEntity::getSendNumber, dto.getSendNumber()).one();
        if (stockDeliveryEntity == null) {
            return Result.success(StockDeliveryEntity.builder().build());
        }
        StockDeliveryEntity entity = deliveryService.getSendOrderDetail(stockDeliveryEntity.getDeliveryId());
        return Result.success(entity);
    }
    
    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_value_chain
            kafka消息method参数说明：
            stockDelivery.add：新增发货记录
            stockDelivery.update：修改发货记录
            stockDelivery.delete：删除发货记录
            stockDelivery.statusChange：发货记录状态变更
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_value_chain"),
                    @Parameter(name = "新增发货记录", description = "stockDelivery.add"),
                    @Parameter(name = "修改发货记录", description = "stockDelivery.update"),
                    @Parameter(name = "删除发货记录", description = "stockDelivery.delete"),
                    @Parameter(name = "发货记录状态变更", description = "stockDelivery.statusChange")
            }, hidden = true)
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<StockDeliveryEntity>> message() {
        return KafkaMessageResult.success();
    }
    
    
}
