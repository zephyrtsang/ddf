package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfscommon.entity.dfs.SysPostEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
public interface SysPostService extends IService<SysPostEntity> {

    /**
     * 岗位列表
     *
     * @return
     */
    Page<SysPostEntity> list(Integer current, Integer size, String status);

    /**
     * 添加岗位
     *
     * @param sysPostEntity
     * @return
     */
    boolean saveEntity(SysPostEntity sysPostEntity);

    /**
     * 通过Id删除岗位
     *
     * @param id
     * @return
     */
    boolean deleteById(Integer id);

    /**
     * 获取该岗位已存在的其他等级
     *
     * @param postName
     * @return
     */
    List<SysPostEntity> getOtherLevels(String postName, Integer id);

    /**
     * 获取岗位树
     *
     * @return List<SysPostEntity>
     */
    List<SysPostEntity> getPostTree();

    /**
     * 岗位添加组员
     *
     * @param id
     * @return
     */
    void bind(Integer id, String userIds);

    /**
     * 获取该岗位对应的用户列表
     *
     * @param id 岗位id
     */
    List<SysUserEntity> getMemberList(Integer id);
    /**
     * 获取启用的岗位列表
     *
     * @return
     */
    List<SysPostEntity> getList();

    /**
     * 更新岗位
     *
     * @param sysPostEntity
     */
    void updateEntity(SysPostEntity sysPostEntity);
}
