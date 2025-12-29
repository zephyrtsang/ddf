package com.yelink.dfs.open.v1.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemAddDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemUpdateDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeTreeInsertDTO;
import com.yelink.dfscommon.entity.dfs.OrderTypeItemEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@Tag(name = "配置中心/V1/单据类型配置接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/order_types")
public class OrderTypeOpenController extends BaseController {

    private final OrderTypeConfigService orderTypeConfigService;

    /**
     * 添加单据大类、业务类型、单据类型
     *
     * @param
     * @return
     */
    @Operation(summary = "添加单据大类、业务类型、单据类型", description = "如果不添加业务类型，系统会默认添加和单据大类名称相同的业务类型数据，" +
            "将单据类型自动放置到业务类型下")
    @PostMapping("/tree/add")
    public Result addTreeNode(@RequestBody List<OrderTypeTreeInsertDTO> insertDTOs) {
        orderTypeConfigService.addTreeNode(insertDTOs);
        return Result.success();
    }

    /**
     * 在具体的业务类型下添加单据类型
     *
     * @param
     * @return
     */
    @Operation(summary = "在具体的业务类型下添加单据类型")
    @PostMapping("/item/add")
    public Result batchAddItem(@RequestBody List<OrderTypeItemAddDTO> insertDTOs) {
        orderTypeConfigService.batchAdd(insertDTOs);
        return Result.success();
    }

    /**
     * 在具体的业务类型下更新单据类型
     *
     * @param
     * @return
     */
    @Operation(summary = "在具体的业务类型下更新单据类型")
    @PostMapping("/item/update")
    public Result batchUpdateItem(@RequestBody List<OrderTypeItemUpdateDTO> updateDTOS) {
        orderTypeConfigService.batchUpdate(updateDTOS);
        return Result.success();
    }

    /**
     * 查询对应单据大类下的单据类型列表
     *
     * @param categoryCode 单据大类编码
     * @return
     */
    @Operation(summary = "查询对应单据大类下的单据类型列表")
    @Parameters({
            @Parameter(name = "code", description = "单据大类编码"),
            @Parameter(name = "showType", description = "展示类型：所有-all 或者 仅启用-enable,不传默认为仅查启用态")
    })
    @GetMapping("/detail/category")
    public Result<List<BusinessTypeListVO>> getOrderTypeListByOrderCategory(@RequestParam(value = "categoryCode") String categoryCode,
                                                                            @RequestParam(value = "showType", defaultValue = "enable", required = false) String showType) {
        // 对外接口调用考虑到使用场景，默认为仅查询启用
        return Result.success(orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(categoryCode).showType(showType).build()));
    }

    /**
     * 查询对应业务类型下的单据类型列表
     *
     * @param businessCode 业务类型编码
     * @return
     */
    @Operation(summary = "查询对应业务类型下的单据类型列表")
    @Parameters({
            @Parameter(name = "code", description = "业务类型编码"),
            @Parameter(name = "showType", description = "展示类型：所有-all 或者 仅启用-enable,不传默认为仅查启用态")
    })
    @GetMapping("/detail/business")
    public Result<List<BusinessTypeListVO>> getOrderTypeListByBusinessType(@RequestParam(value = "businessCode") String businessCode,
                                                                           @RequestParam(value = "showType", defaultValue = "enable", required = false) String showType) {
        // 对外接口调用考虑到使用场景，默认为仅查询启用
        return Result.success(orderTypeConfigService.getOrderTypeListByBusinessType(OrderTypeSelectDTO.builder().businessCode(businessCode).showType(showType).build()));
    }

    /**
     * 查询单据类型详情
     *
     * @param
     * @return
     */
    @Operation(summary = "查询单据类型详情")
    @GetMapping("/item/detail")
    public Result<OrderTypeItemEntity> getOrderTypeDetail(@RequestParam(value = "id") Integer id) {
        return Result.success(orderTypeConfigService.getOrderTypeDetail(id));
    }

    /**
     * 根据单据大类编码获取默认单据类型编码
     *
     * @param categoryCode 单据大类编码
     * @return 默认的单据类型对象
     */
    @Operation(summary = "根据单据大类编码获取默认单据类型编码")
    @GetMapping("/default")
    public Result<OrderTypeInfoVO> getDefaultOrderTypeCodeByCategoryCode(@RequestParam(value = "categoryCode") String categoryCode) {
        return Result.success(orderTypeConfigService.getDefaultOrderTypeCodeByCategoryCode(categoryCode));
    }

    /**
     * 根据业务类型编码获取默认单据类型编码
     *
     * @param businessCode 单据大类编码
     * @return 默认的单据类型对象
     */
    @Operation(summary = "根据业务类型编码获取默认单据类型编码")
    @GetMapping("/default/by_business_code")
    public Result<OrderTypeInfoVO> getDefaultOrderTypeCodeByBusinessCode(@RequestParam(value = "businessCode") String businessCode) {
        return Result.success(orderTypeConfigService.getDefaultOrderTypeCodeByBusinessCode(businessCode));
    }

    /**
     * 根据单据大类编码、单据类型编码获取业务类型
     *
     * @param categoryCode 单据大类编码
     * @param orderTypeCode 单据类型编码
     * @return 单据类型编码
     */
    @Operation(summary = "根据单据大类编码、单据类型编码获取业务类型")
    @GetMapping("/business_type/info")
    public Result<OrderTypeInfoVO> getBusinessTypeByCategoryCodeAndOrderTypeCode(@RequestParam(value = "categoryCode") String categoryCode,
                                                                                 @RequestParam(value = "orderTypeCode") String orderTypeCode) {
        return Result.success(orderTypeConfigService.getBusinessTypeByCategoryCodeAndOrderTypeCode(categoryCode, orderTypeCode));
    }


}
