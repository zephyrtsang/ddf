package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.SysUserColumnRecordEntity;
import com.yelink.dfs.open.v2.common.config.dto.ColumnConfDTO;
import com.yelink.dfs.open.v2.common.config.dto.ColumnConfSelectDTO;

/**
 * @description: 用户列信息接口
 * @author: Chenshuainan
 * @time: 2021/12/04
 */
public interface SysUserColumnRecordService extends IService<SysUserColumnRecordEntity> {

    SysUserColumnRecordEntity getColumnConf(ColumnConfSelectDTO selectDTO);

    void saveOrUpdateColumnConf(ColumnConfDTO dto);
}
