package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author xiong
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface FormFieldInterface {

    /**
     * 查询表单字段规则详情
     *
     * @param dto 采购订单
     * @return
     */
    @RequestMapping("/v1/open/form/field/config/rule/detail")
    ResponseData detailRuleByFullPathCode(@RequestBody FullRouteCodeDTO dto);

    /**
     * 获取单据拓展字段的中文名
     *
     * @param configDTO 采购订单
     * @return
     */
    @RequestMapping("/v1/open/form/field/config/get/extend/field/name")
    ResponseData getExtendFieldNameMap(@RequestBody FullPathCodeDTO configDTO);


}
