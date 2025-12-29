package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveConfigAddDTO;
import com.yelink.dfs.entity.approve.config.ApproveConfigEntity;
import com.yelink.dfs.entity.user.SysUserEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveConfigService extends IService<ApproveConfigEntity> {

    /**
     * 获取所有审批配置
     *
     * @return
     */
    List<ApproveConfigEntity> getList();

    Boolean getConfigByCode(String code);

    List<SysUserEntity> getApproveUsersByCode(String code);

    /**
     * 根据code 获取指定审批配置
     *
     * @param code
     */
    ApproveConfigEntity selectByCode(String code);

    /**
     * 批量保存审批配置
     *
     * @param
     * @return
     */
    void saveOrUpdateBatchById(List<ApproveConfigEntity> list);

    /**
     * 添加外置审批
     * @param dto 入参
     */
    void addApproveConfig(ApproveConfigAddDTO dto);

    /**
     * 删除审批项
     * @param id 项id
     */
    void deleteApproveConfig(Integer id);
}
