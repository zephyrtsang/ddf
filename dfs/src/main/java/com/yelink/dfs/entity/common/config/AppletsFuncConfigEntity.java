package com.yelink.dfs.entity.common.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @description: 小程序功能开启关闭脚本数据格式
 * @author: shuang
 * @time: 2022/9/23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppletsFuncConfigEntity implements Serializable {

    //操作对象：具体小程序
    //目标对象：功能点
    //操作方式：license配置
    //属性key：开关
    //属性值：打开/关闭

    //比如：  老化管理小程序通过license配置 老化下加按钮功能点 关闭

    /**
     * 功能点权限ID
     */
    private String id;

    private Boolean enable;


}
