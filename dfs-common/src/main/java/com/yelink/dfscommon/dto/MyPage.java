package com.yelink.dfscommon.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

/**
 * @description:
 * @author: shuang
 * @time: 2022/7/27
 */
@Data
public class MyPage<T> extends Page<T> {

    private Object dto;


    public MyPage(long current, long size) {
        super(current, size);
    }

    public MyPage(long current, long size, long total) {
        super(current, size, total);
    }


}
