package com.yelink.dfs.common;


import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.HtmlUtils;

import java.beans.PropertyEditorSupport;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;


/**
 * 控制器支持类:控制层请继承此类
 *
 * @author shuang
 */
@Slf4j
public abstract class BaseController extends ResponseData {

    @Resource
    protected UserAuthenService userAuthenService;
    @Resource
    protected SysUserService sysUserService;

    public MyAuthenticationUserDetail getUserInfo() {
        return userAuthenService.getUserInfo();

    }

    public String getUsername() {
        return userAuthenService.getUsername();
    }

    public String getNickname() {
        return sysUserService.getNicknameByUsername(this.getUsername());
    }

    public static String getToken() {
        HttpServletRequest req = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        return req.getHeader("Authorization");
    }

    @InitBinder
    protected void initBinder(WebDataBinder binder) {
        // String类型HTML编码转义
        binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                setValue(text == null ? null : HtmlUtils.htmlUnescape(text.trim()));
            }

            @Override
            public String getAsText() {
                Object value = getValue();
                return value != null ? value.toString() : "";
            }
        });
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                ZoneId zoneId = ZoneId.systemDefault();
                //Combines this date-time with a time-zone to create a  ZonedDateTime.
                ZonedDateTime zdt;
                if (text.length() == 10) {
                    zdt = LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atZone(zoneId);
                } else {
                    zdt = LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).atZone(zoneId);
                }
                Date date = Date.from(zdt.toInstant());
                setValue(date);
            }
        });
    }


}
