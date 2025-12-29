package com.yelink.dfs.inner;

import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfscommon.api.dfs.YelinkJZAppsInterface;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.dto.AppMessageDTO;
import com.yelink.inner.common.PushProxyService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhuang
 * @description 调用维修统一接口
 * @Date 2021/7/22
 */
@Slf4j
@AllArgsConstructor
@RestController
public class YelinkJZAppsController implements YelinkJZAppsInterface {

    private PushProxyService pushProxyService;
//    private YelinkAppsInterface yelinkAppsInterface;
//    private AppsService appsService;
    private final OpenApiConfigService openApiConfigService;


    @Override
    public void pushMessage(AppMessageDTO appMessageDTO) {
        // 创建dfs服务名，用于推送消息至精致平台，默认向所有用户进行推送
        appMessageDTO.setServiceNumId(appMessageDTO.getServiceNumId());
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(appMessageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        yelinkAppsInterface.pushMessage(appsService.getToken(), appMessageDTO);
    }
}
