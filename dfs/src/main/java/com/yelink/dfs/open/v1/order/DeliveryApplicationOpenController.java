package com.yelink.dfs.open.v1.order;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfscommon.api.ams.DeliveryApplicationOrderInterface;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationDetailDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationInsertDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationUpdateDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

/**
 * @author yejiarun
 * @date 2021/5/7 17:52
 */
@Tag(name = "任务中心/V1/销售出货单接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/delivery/application")
public class DeliveryApplicationOpenController extends BaseController {
    
    private DeliveryApplicationOrderInterface deliveryApplicationOrderInterface;
    
    /**
     * 查询销售出货单记录列表
     *
     * @return
     */
    @Operation(summary = "查询销售出货单记录列表")
    @PostMapping("/list")
    public Result<PageResult<DeliveryApplicationEntity>> getList(@RequestBody DeliveryApplicationSelectDTO dto) {
        return Result.success(deliveryApplicationOrderInterface.getList(dto));
    }
    
    /**
     * 创建销售出货单单
     *
     * @return
     */
    @Operation(summary = "创建销售出货单单")
    @PostMapping("/create")
    public Result<Integer> createSendOrder(@RequestBody @Validated({DeliveryApplicationInsertDTO.Insert.class}) DeliveryApplicationInsertDTO insertDTO, BindingResult bindingResult) {
        return Result.success(deliveryApplicationOrderInterface.createDeliveryApplicationOrder(insertDTO));
    }
    
    /**
     * 创建生效的销售出货单单
     *
     * @return
     */
    @Operation(summary = "创建生效的销售出货单单", description = "返回状态码说明：\n" +
            "7018：未找到该出销售出货单单\n" +
            "7008：流程已结束，不可修改\n" +
            "7009：状态修改不符合流程，请重新选择")
    @PostMapping("/create/released")
    public Result<Integer> createReleasedDeliveryApplication(@RequestBody @Validated({DeliveryApplicationInsertDTO.Insert.class}) DeliveryApplicationInsertDTO insertDTO, BindingResult bindingResult) {
        return Result.success(deliveryApplicationOrderInterface.createDeliveryApplicationOrder(insertDTO));
    }
    
    
    /**
     * 更新销售出货单单
     *
     * @param updateDTO
     * @return
     */
    @Operation(summary = "更新销售出货单单", description = "返回状态码说明：\n" +
            "7018：未找到该出销售出货单单\n" +
            "7008：流程已结束，不可修改\n" +
            "7009：状态修改不符合流程，请重新选择")
    @PutMapping("/update")
    public Result updateDeliveryApplication(@RequestBody @Validated({DeliveryApplicationUpdateDTO.Update.class}) DeliveryApplicationUpdateDTO updateDTO, BindingResult bindingResult) {
        return Result.success(deliveryApplicationOrderInterface.updateDeliveryApplicationOrder(updateDTO));
    }
    
    /**
     * 删除销售出货单单
     *
     * @param id
     * @return
     */
    @Parameter(name = "id", description = "销售出货单单ID")
    @Operation(summary = "删除销售出货单单", description = "返回状态码说明：\n" +
            "7012：单据已发放，不可删除")
    @DeleteMapping("/delete/{id}")
    public Result deleteDeliveryApplication(@PathVariable Integer id) {
        deliveryApplicationOrderInterface.deleteDeliveryApplicationOrderById(id);
        return Result.success();
    }
    
    /**
     * 通过id查询销售出货单单详情
     *
     * @param applicationId
     * @return
     */
    @Parameter(name = "applicationId", description = "销售出货单单ID")
    @Operation(summary = "通过id查询销售出货单单详情")
    @GetMapping("/detail/{applicationId}")
    public Result<DeliveryApplicationEntity> getDeliveryApplicationDetail(@PathVariable Integer applicationId) {
        return Result.success(deliveryApplicationOrderInterface.getDeliveryApplicationDetail(applicationId));
    }
    
    /**
     * 通过销售出货单单号查询销售出货单单详情
     *
     * @param dto)
     * @return
     */
    @Operation(summary = "通过销售出货单单号查询销售出货单单详情")
    @PostMapping("/detail/code")
    public Result<DeliveryApplicationEntity> getDeliveryApplicationDetailByCode(@RequestBody DeliveryApplicationDetailDTO dto) {
        return Result.success(deliveryApplicationOrderInterface.getDeliveryApplicationDetailByCode(dto));
    }
}
