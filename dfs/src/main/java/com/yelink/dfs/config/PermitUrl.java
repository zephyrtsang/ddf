package com.yelink.dfs.config;

import java.util.Arrays;
import java.util.List;

/**
 * @Description: 不需要拦截的地址统一配置
 * @Author: zengzhengfu
 * @Date: 2021/12/10
 */
public class PermitUrl {


    public static List<String> PERMIT_URL_LIST = Arrays.asList(
            "/oauth/**",
            "/user/forget/password",
            "/user/forget/password/sms/code",
            "/facilities/cubicle/board/**",
            "/lines/board/**",
            "/facilities/cubicle/bind/*/**",
            "/socket/**",
            "/sensors/record/all",
            "/sensors/screen",
            "/sensors/safety/list",
            "/statistics/**",
            "/lines/list/app",
            "/crafts/list",
            "/products/list",
            "/procedures/list",
            "/facilities/input/state",
            "/facilities/history/state/*",
            "/lines/input/**",
            "/lines/history/count*",
            "/devices/screen",
            "/lcds/list/facilities/*",
            "/linkages/**",
            "/screens/**",
            "/models/line/list",
            "/home/**",
            "/delete/maintain/permission",
            "/insert/maintain/permission",
            "/work/calendar/begin/range",
            "/dispatch/**",
            "/orders/select/*",
            "/orders/schedule/state/*",
            "/dfs/oauth/token",
            "/v*/open/**",
            "/inner/**",
            "/base/func/config/is/open/operation/order",
            "/report/file/preview",
            "/synchronize/**",
            "/whitecard/get",
            "/videos/**",
            "/sys/get/backup/table",
            //swagger放开路径
            "/v2/api-docs-ext",
            "/actuator/**",
            "/swagger-ui.html",
            "/webjars/**",
            "/swagger-resources/**",
            "/v2/api-docs/**",
            "/v3/api-docs/**",
            "/open/api-docs/**",
            "/open/message/docs",
            "/druid/**",
            "/sys/test",
            // 业务配置信息允许被第三方调用，用于一些逻辑运算
            "/config/**",
            "/wechat/feedback",
            "/office/*"
    );
}
