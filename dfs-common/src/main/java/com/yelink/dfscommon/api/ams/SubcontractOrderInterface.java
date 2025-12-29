package com.yelink.dfscommon.api.ams;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.ams.subcontract.SubcontractOrderSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * @author sunwu
 * @Date 2024/4/12 10:50
 */
@FeignClient(value = "ams", path = "/ams")
public interface SubcontractOrderInterface {

    /**
     * 委外订单列表对外接口
     *
     * @param selectDTO
     * @return
     */
    @ExceptionCatch
    @PostMapping("/v1/open/subcontract/orders/list")
    ResponseData getList(@RequestBody SubcontractOrderSelectDTO selectDTO);

}
