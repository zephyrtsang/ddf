package com.yelink.dfs.service.terminal;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.terminal.vo.PadPermissionVO;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.dto.SysPermissionDTO;

import java.util.List;

public interface SysPadService extends IService<SysPadEntity> {


    /**
     * 查询Pad权限列表
     *
     * @param name Pad 名称
     * @param mac         Pad Mac地址
     * @param current
     * @param size
     * @return
     */
    Page<PadPermissionVO> list(Integer current, Integer size, String name, String mac, String username);

    /**
     * 根据id判断pad是否存在
     *
     * @param id
     * @return
     */
    boolean padIdIsExist(Integer id);

    /**
     * 通过ID查询Pad
     *
     * @param id
     * @return
     */
    SysPadEntity selectById(Integer id);

    /**
     * 批量添加Pad MAC地址不可重复
     *
     * @param entityList
     * @return
     */
    void insertEntity(List<SysPadEntity> entityList, String username);

    /**
     * 编辑Pad 信息
     *
     * @param entity
     * @return
     */
    void updateById(SysPadEntity entity, String username);

    /**
     * 通过Id删除Pad权限
     *
     * @param padId
     * @return
     */
    SysPadEntity deleteByPadId(Integer padId, String username);


    /**
     * 根据设备MAC获取设备权限
     */
    List<SysPermissionEntity> getPermissionByUser(String username);

    /**
     * 根据id获取当前pad终端权限列表
     *
     * @return
     */
    List<SysPermissionDTO> getPermissionListByPadId(String padId);

    /**
     * 获取所有终端权限列表
     */
    List<SysPermissionDTO> getAllPermissionList();

    /**
     * 新增终端设备
     * @param sysPadEntity
     * @return
     */
    SysPadEntity addTerminal(SysPadEntity sysPadEntity);

    /**
     * 编辑终端设备详情
     * @param entity
     * @param username
     */
    SysPadEntity updateDetailById(SysPadEntity entity, String username);

    /**
     * 根据小程序一级权限id 获取对应按钮权限
     * @param id
     * @return
     */
    List<SysPermissionEntity> getAppPermissionById(String id);

    /**
     * 根据终端设备mac查询设备
     * @return
     */
    SysPadEntity getByMac(String mac);
}
