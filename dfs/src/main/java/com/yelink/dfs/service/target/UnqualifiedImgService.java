package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.UnqualifiedImgEntity;

/**
 * @author sunwu
 * @Date 2022/11/25 10:45
 */
public interface UnqualifiedImgService extends IService<UnqualifiedImgEntity> {

    String[] getImgByReportLineId(Integer id);
}
