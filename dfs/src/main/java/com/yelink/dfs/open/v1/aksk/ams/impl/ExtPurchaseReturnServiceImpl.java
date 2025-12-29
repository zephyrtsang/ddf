package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseReturnInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对外调用AMS的 采购退料 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtPurchaseReturnServiceImpl implements ExtPurchaseReturnInterface {

    private OpenApiConfigService openApiConfigService;

}
