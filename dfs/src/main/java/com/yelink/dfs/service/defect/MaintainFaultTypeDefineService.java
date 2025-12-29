package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;

import java.util.List;

/**
 * 故障类型定义
 */
public interface MaintainFaultTypeDefineService extends IService<MaintainFaultTypeDefineEntity> {
    /**
     * 分页查询故障告警分类列表
     *
     * @param pageSize
     * @param currentPage
     * @param name
     * @return
     */
    Page<MaintainFaultTypeDefineEntity> getList(Integer pageSize, Integer currentPage, String name);

    /**
     * 新增故障告警分类
     *
     * @param entity
     * @return
     */
    Boolean add(MaintainFaultTypeDefineEntity entity);

    /**
     * 编辑故障告警分类
     *
     * @param entity
     * @return
     */
    Boolean edit(MaintainFaultTypeDefineEntity entity);

    /**
     * 删除故障告警分类
     *
     * @param id
     */
    void delete(Integer id);

    /**
     * 查询故障告警类型
     *
     * @return
     */
    List<TypeEnumDTO> listFaultTypes();

    /**
     * 根据codes获取names
     *
     * @param codes
     * @return
     */
    String getNameBycode(String codes);

    /**
     * 通过code获取故障类型
     *
     * @param code
     * @return
     */
    MaintainFaultTypeDefineEntity getEntityByCode(String code);
}
