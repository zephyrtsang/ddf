package com.yelink.dfs.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfscommon.entity.dfs.SysPostUserEntity;

import java.util.List;

/**
 * SysJobMapper
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
public interface SysPostUserMapper extends BaseMapper<SysPostUserEntity> {

    /**
     * 通过用户名查询岗位名称
     *
     * @param userNames
     * @return
     */
    List<SysPostUserEntity> getPostNameList(List<String> userNames);
}
