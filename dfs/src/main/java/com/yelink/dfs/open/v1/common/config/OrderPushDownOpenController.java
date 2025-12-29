package com.yelink.dfs.open.v1.common.config;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownItemService;
import com.yelink.dfs.service.common.config.OrderPushDownItemVerifyService;
import com.yelink.dfs.service.common.config.OrderPushDownItemWriteBackService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.common.config.OrderPushDownWriteBackStrategyService;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import com.yelink.dfscommon.dto.pushdown.item.*;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemVerifyEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemWriteBackEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownWriteBackStrategyEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.pushdown.AbstractOrderPushDownItemVO;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@Tag(name = "配置中心/V1/下推配置接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/order_push_downs")
public class OrderPushDownOpenController extends BaseController {

    @Resource
    private OrderPushDownRecordService orderPushDownRecordService;
    @Resource
    private OrderPushDownItemService orderPushDownItemService;
    @Resource
    private OrderPushDownItemWriteBackService orderPushDownItemWriteBackService;
    @Resource
    private OrderPushDownItemVerifyService orderPushDownItemVerifyService;
    @Resource
    private OrderPushDownWriteBackStrategyService orderPushDownWriteBackStrategyService;
    @Resource
    private OrderPushDownConfigService orderPushDownConfigService;

    /**
     * 查询下推记录列表，包含所有的目标单据记录
     *
     * @return
     */
    @Operation(summary = "查询下推记录列表", description = "查询下推记录列表，包含所有的目标单据记录")
    @PostMapping("/record/list")
    public Result<PageResult<OrderPushDownRecordEntity>> getRecordList(@RequestBody PushDownRecordSelectDTO selectDTO) {
        return Result.success(orderPushDownRecordService.getRecordList(selectDTO));
    }

    /**
     * 查询下推记录列表，仅包含源单据记录，此方法用于获取源单据下推次数以及源单据下推数量
     *
     * @return
     */
    @Operation(summary = "查询下推记录列表", description = "查询下推记录列表，仅包含源单据记录，此方法用于获取源单据下推次数以及源单据下推数量")
    @PostMapping("/source/record/list")
    public Result<List<OrderPushDownRecordEntity>> getSourceRecordList(@RequestBody PushDownRecordSelectDTO selectDTO) {
        return Result.success(orderPushDownRecordService.getSourceRecordList(selectDTO));
    }

    /**
     * 新增下推记录
     *
     * @return
     */
    @Operation(summary = "新增下推记录", description = "新增下推记录")
    @OpLog(
        module = "下推",
        opType = OperationType.PUSH,
        objectId = "#{targetOrderNumber}",
        objectType = "#{targetOrderTypeName}",
        detail = """
                从原单据号#{sourceOrderNumber}下推到【#{targetOrderTypeName}】#{targetOrderNumber}
                原单据下推数量：#{pushDownQuantity}
                目标单据物料编码：#{targetOrderMaterialCode}"""
    )
    @PostMapping("/record/add")
    public Result batchAddRecord(@RequestBody List<OrderPushDownRecordEntity> entities) {
        List<OrderPushDownRecordEntity> recordEntities = orderPushDownRecordService.batchAddRecord(entities);
        return Result.success(recordEntities);
    }

    /**
     * 更新下推记录
     *
     * @return
     */
    @Operation(summary = "更新目标单据异常情况描述", description = "目标单据作为查询条件，仅能修改异常情况描述")
    @PostMapping("/record/update")
//    @OpLog(
//            module = "下推模块",
//            opType = OperationType.UPDATE,
//            objectType = "下推记录",
//            detail = "更新了目标单据#{targetOrderNumber}的异常描述:#{abnormalRemark}",
//            serviceClass = OrderPushDownRecordService.class,
//            idField = "targetOrderNumber"
//    )
    public Result batchUpdateRecord(@RequestBody List<PushDownRecordUpdateAbnormalRemarkDTO> entities) {
        orderPushDownRecordService.batchUpdateAbnormalRemarkRecord(JacksonUtil.convertArray(entities, OrderPushDownRecordEntity.class));
        return Result.success();
    }

    /**
     * 更新下推记录
     *
     * @return
     */
    @OpLog(
            module = "下推",
            opType = OperationType.UPDATE,
            objectId = "#{targetOrderNumber}",
            objectType = "下推记录",
            detail = "更新了下推记录"
    )
    @Operation(summary = "更新下推记录", description = "id作为查询条件，其他字段均可更新")
    @PostMapping("/record/update/id")
    public Result batchUpdateRecordById(@RequestBody List<PushDownRecordUpdateDTO> entities) {
        orderPushDownRecordService.batchUpdateRecordById(JacksonUtil.convertArray(entities, OrderPushDownRecordEntity.class));
        return Result.success();
    }

    /**
     * 删除下推记录
     *
     * @return
     */
    @OpLog(
            module = "下推",
            opType = OperationType.DELETE,
            objectType = "下推记录",
            detail = "删除了下推记录"
    )
    @Operation(summary = "删除下推记录", description = "删除下推记录")
    @DeleteMapping("/record/delete")
    public Result deleteRecord(@RequestBody @Validated PushDownRecordDeleteDTO deleteDTO) {
        orderPushDownRecordService.deleteRecord(deleteDTO);
        return Result.success();
    }

    /**
     * 添加下推树节点
     *
     * @param
     * @return
     */
    @Operation(summary = "添加下推树节点")
    @PostMapping("/tree/add")
    public Result addTreeNode(@RequestBody PushDownTreeInsertDTO insertDTO) {
        orderPushDownConfigService.addTreeNode(insertDTO);
        return Result.success();
    }

    /**
     * 添加下推规则
     *
     * @param
     * @return
     */
    @Operation(summary = "添加下推规则", description = "添加下推规则")
    @PostMapping("/item/add/rule")
    public Result itemAdd(@RequestBody PushDownRuleItemAddDTO addDTO) {
        addDTO.setType(PushDownItemTypeEnum.RULE);
        orderPushDownItemService.add(addDTO);
        return Result.success();
    }
    /**
     * 添加校验规则
     *
     * @param
     * @return
     */
    @PostMapping("/item/add/verify")
    public Result itemAddVerify(@RequestBody @Valid PushDownVerifyItemAddDTO addDTO) {
        addDTO.setType(PushDownItemTypeEnum.VERIFY);
        orderPushDownItemService.add(addDTO);
        return Result.success();
    }


    /**
     * 查询规则详情
     *
     * @param
     * @return
     */
    @Operation(summary = "查询规则详情", description = "查询规则详情")
    @GetMapping("/item/detail")
    public Result<AbstractOrderPushDownItemVO> itemDetail(@RequestParam Integer id) {
        return Result.success(orderPushDownItemService.getDetail(id));
    }

    /**
     * 查询 下推项 列表
     *
     * @param dto 查询参数
     * @return 下推项 列表
     */
    @RequestMapping("/item/list")
    public Result<List<OrderPushDownItemEntity>> itemList(@RequestBody PushDownItemSelectDTO dto) {
        List<OrderPushDownItemEntity> list = orderPushDownItemService.lambdaQuery()
                .eq(dto.getEnable() != null, OrderPushDownItemEntity::getEnable, dto.getEnable())
                .eq(OrderPushDownItemEntity::getConfigPath, dto.getConfigPath())
                .eq(OrderPushDownItemEntity::getType, dto.getType())
                .eq(StringUtils.isNotEmpty(dto.getDescription()), OrderPushDownItemEntity::getDescription, dto.getDescription())
                .eq(StringUtils.isNotEmpty(dto.getCode()), OrderPushDownItemEntity::getCode, dto.getCode())
                .eq(StringUtils.isNotEmpty(dto.getInstanceType()), OrderPushDownItemEntity::getInstanceType, dto.getInstanceType())
                .list();
        return Result.success(list);
    }

    /**
     * 查询 下推项_回写 列表
     *
     * @param ids ids
     * @return 下推项_回写 列表
     */
    @RequestMapping("/item_write_back/ids")
    public Result<List<OrderPushDownItemWriteBackEntity>> itemWriteBackByItemIds(@RequestBody List<Integer> ids) {
        return Result.success(orderPushDownItemWriteBackService.getByItemIds(ids));
    }

    /**
     * 查询 下推项_校验 列表
     *
     * @param ids ids
     * @return 下推项_校验 列表
     */
    @RequestMapping("/item_verify/ids")
    public Result<List<OrderPushDownItemVerifyEntity>> itemVerifyByItemIds(@RequestBody List<Integer> ids) {
        return Result.success(orderPushDownItemVerifyService.getByItemIds(ids));
    }

    /**
     * 查询 下推_策略 列表
     *
     * @param ids ids
     * @return 下推_策略 列表
     */
    @RequestMapping("/write_back_strategy/ids")
    public Result<List<OrderPushDownWriteBackStrategyEntity>> writeBackStrategyIds(@RequestBody List<Integer> ids) {
        List<OrderPushDownWriteBackStrategyEntity> strategies = CollUtil.isEmpty(ids) ? Collections.emptyList() : orderPushDownWriteBackStrategyService.listByIds(ids);
        return Result.success(strategies);
    }

    /**
     * 将下推配置中的数据包装成map返回，value是json格式数据，value是json格式数据
     *
     * @return
     */
    @Operation(summary = "将下推配置中的数据包装成map返回，value是json格式数据", description = "将下推配置中的数据包装成map返回，value是json格式数据，并包装成map返回，value是json格式数据")
    @PostMapping("/value/map")
    public Result<Map<String, String>> getValueMap(@RequestBody List<OrderPushDownConfigValueEntity> valueList) {
        return Result.success(orderPushDownConfigService.getValueMap(valueList));
    }

    /**
     * 查询下推树
     *
     * @param dto 全路径编码DTO
     * @return 下推树结构
     */
    @Operation(summary = "查询下推树，根据全路径编码查询下推树结构")
    @PostMapping("/tree/list")
    public Result<List<OrderPushDownConfigEntity>> getTreeByFullPathCode(@RequestBody PushDownFullPathCodeDTO dto) {
        return Result.success(orderPushDownConfigService.getTreeByFullPathCode(dto));
    }



}
