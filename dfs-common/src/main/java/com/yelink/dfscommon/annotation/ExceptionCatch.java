package com.yelink.dfscommon.annotation;


//import com.netflix.client.ClientException;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.UnknownHostException;

/**
 * 服务间调用异常捕获注解
 *
 * @author zhenghengqiu
 */

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExceptionCatch {

    // 异常类
    Class[] exceptions() default {UnknownHostException.class};

}



