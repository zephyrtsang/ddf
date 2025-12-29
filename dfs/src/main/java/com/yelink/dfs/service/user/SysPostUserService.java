package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.SysPostUserEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
public interface SysPostUserService extends IService<SysPostUserEntity> {

    /**
     * 通过用户名查询岗位名称
     *
     * @param userNames 用户名,不传查全部
     * @return Map<String, SysPostUserEntity>, key:用户名,value:用户昵称
     */
    Map<String, SysPostUserEntity> getPostNameMap(List<String> userNames);
}
