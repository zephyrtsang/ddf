package com.yelink.dfscommon.api.ams;

import com.yelink.dfscommon.dto.dfs.BatchDeleteOrderDTO;
import com.yelink.dfscommon.dto.dfs.BatchDeleteOrderMaterialDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationAddDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationDetailDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationInsertDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationMaterialAddDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationMaterialUpdateDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationQueryDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationUpdateDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationV2SelectDTO;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationV2UpdateDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @description: 销售订单
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "ams", path = "/ams")
public interface DeliveryApplicationOrderInterface {

    /**
     * 查询销售出货单记录列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/v1/open/delivery/application/list")
    ResponseData getList(@RequestBody DeliveryApplicationSelectDTO dto);
    
    /**
     * 通过销售出货单单号查询销售出货单单详情
     *
     * @param dto
     * @return
     */
    @PostMapping("/v1/open/delivery/application/detail/code")
    ResponseData getDeliveryApplicationDetailByCode(@RequestBody DeliveryApplicationDetailDTO dto);
    
    /**
     * 通过id查询销售出货单单详情
     *
     * @param applicationId
     * @return
     */
    @GetMapping("/v1/open/delivery/application/detail/{applicationId}")
    ResponseData getDeliveryApplicationDetail(@PathVariable(value = "applicationId") Integer applicationId);

    /**
     * 创建销售发货单
     *
     * @param dto
     * @return
     */
    @PostMapping("/v1/open/delivery/application/create")
    ResponseData createDeliveryApplicationOrder(@RequestBody DeliveryApplicationInsertDTO dto);

    /**
     * 创建生效销售发货单
     *
     * @param dto
     * @return
     */
    @PostMapping("/v1/open/delivery/application/create/released")
    ResponseData createReleasedDeliveryApplicationOrder(@RequestBody DeliveryApplicationInsertDTO dto);

    /**
     * 更新销售发货单
     *
     * @param dto
     * @return
     */
    @PostMapping("/v1/open/delivery/application/update")
    ResponseData updateDeliveryApplicationOrder(@RequestBody DeliveryApplicationUpdateDTO dto);

    /**
     * 删除销售发货单
     *
     * @param id
     * @return
     */
    @PostMapping("/v1/open/delivery/application/delete/{id}")
    ResponseData deleteDeliveryApplicationOrderById(@PathVariable(value = "id") Integer id);




    /**
     * 批量新增基础信息
     *
     * @param orderAdds
     * @return
     */
    @PostMapping("/v2/open/delivery/application/batch/add}")
    ResponseData batchAdd(@RequestBody List<DeliveryApplicationAddDTO> orderAdds);

    /**
     * 批量更新基础信息
     *
     * @param orderUpdates
     * @return
     */
    @PostMapping("/v2/open/delivery/application/batch/update}")
    ResponseData batchUpdate(@RequestBody List<DeliveryApplicationV2UpdateDTO> orderUpdates);

    /**
     * 批量删除单据信息
     *
     * @param batchDeleteOrderDTO
     * @return
     */
    @PostMapping("/v2/open/delivery/application/batch/delete}")
    ResponseData batchDelete(@RequestBody BatchDeleteOrderDTO batchDeleteOrderDTO);

    /**
     * 查询基础信息
     *
     * @param queryDTO
     * @return
     */
    @PostMapping("/v2/open/delivery/application/list}")
    ResponseData list(@RequestBody DeliveryApplicationQueryDTO queryDTO);

    /**
     * 查询详情基础信息
     *
     * @param orderDetailSelectDTO
     * @return
     */
    @PostMapping("/v2/open/delivery/application/detail}")
    ResponseData detail(@RequestBody DeliveryApplicationV2SelectDTO orderDetailSelectDTO);

    /**
     * 新增物料行信息
     *
     * @param orderMaterialAddDTOS
     * @return
     */
    @PostMapping("/v2/open/delivery/application/materials/batch/add}")
    ResponseData materialsBatchAdd(@RequestBody List<DeliveryApplicationMaterialAddDTO> orderMaterialAddDTOS);

    /**
     * 更新物料行信息
     *
     * @param orderMaterialUpdateDTOS
     * @return
     */
    @PostMapping("/v2/open/delivery/application/materials/batch/update}")
    ResponseData materialsBatchUpdate(@RequestBody List<DeliveryApplicationMaterialUpdateDTO> orderMaterialUpdateDTOS);

    /**
     * 删除物料行信息
     *
     * @param batchDeleteOrderMaterialDTOS
     * @return
     */
    @PostMapping("/v2/open/delivery/application/materials/batch/delete}")
    ResponseData materialsBatchDelete(@RequestBody List<BatchDeleteOrderMaterialDTO> batchDeleteOrderMaterialDTOS);

    /**
     * 查询销售出货物料列表
     *
     * @param queryDTO
     * @return
     */
    @PostMapping("/v2/open/delivery/application/materials/list}")
    ResponseData materialsList(@RequestBody DeliveryApplicationQueryDTO queryDTO);

    /**
     * 同步接口
     *
     * @param orderAdds
     * @return
     */
    @PostMapping("/v2/open/delivery/application/upsert}")
    ResponseData upsert(@RequestBody List<DeliveryApplicationAddDTO> orderAdds);

}
