package com.yelink.dfscommon.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_synchronize_config")
public class SynchronizeRequestDTO {

    private static final long serialVersionUID = 1L;


    /**
     * 服务地址
     */
    private String url;

    /**
     * 帐套Id
     */
    private String dbId;

    /**
     * 用户名
     */
    private String user;

    /**
     * 密码
     */
    private String password;

    /**
     * 语言
     */
    private String lang;

    /**
     * cron表达式
     */
    private String timeCron;

    /**
     * 策略者模块名
     */
    private String modelName;

    /**
     * 时间
     */
    private String dateString;

    /**
     * 是否下发
     */
    private Boolean isSyn;

}
