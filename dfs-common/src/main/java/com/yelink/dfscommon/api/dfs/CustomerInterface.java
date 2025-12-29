package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.CustomerSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/9/5 20:45
 */
@FeignClient(value = "dfs", path = "/api")
public interface CustomerInterface {
    /**
     * 通过客户code查询客户信息
     *
     * @param customerCode
     * @return
     */
    @RequestMapping("/inner/get/customer/by/code")
    ResponseData getCustomerByCode(@RequestParam String customerCode);

    /**
     * 通过客户codes查询客户信息
     *
     * @param customerCodes
     * @return
     */
    @GetMapping("/inner/list/customer")
    ResponseData listCustomerByCodes(@RequestParam String customerCodes);

    /**
     * 通过客户名称查询客户信息(模糊查询)
     *
     * @param customerName
     * @return
     */
    @GetMapping("/inner/customer/like/name")
    ResponseData listCustomerLikeName(@RequestParam String customerName);

    /**
     * 查询客户列表
     * @param dto 入参
     * @return
     */
    @RequestMapping("/inner/customers/list")
    ResponseData getCustomerList(@RequestBody CustomerSelectDTO dto);
}
