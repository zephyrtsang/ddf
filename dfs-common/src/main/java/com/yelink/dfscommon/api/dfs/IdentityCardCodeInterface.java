package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.IdentityCardCodeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/9/6 17:26
 */
@FeignClient(value = "dfs", path = "/api")
public interface IdentityCardCodeInterface {

    /**
     * 根据身份牌查询关联信息
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/identity/card/code/get")
    ResponseData getEntity(@RequestParam String code);

    /**
     * 绑定
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/identity/card/code/bind")
    ResponseData bind(@RequestBody IdentityCardCodeDTO dto);

}
