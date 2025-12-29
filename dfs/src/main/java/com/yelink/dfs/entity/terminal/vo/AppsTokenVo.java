package com.yelink.dfs.entity.terminal.vo;

import com.yelink.inner.entity.AppsToken;
import lombok.Data;

/**
 * @author Chensn
 * @description 用于接收小程序token的实体类Vo
 * @Date 2021/6/17
 */
@Data
public class AppsTokenVo {
    private String code;
    private AppsToken data;
}
