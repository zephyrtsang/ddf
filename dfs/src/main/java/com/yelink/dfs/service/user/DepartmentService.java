package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.DepartmentEntity;
import com.yelink.dfs.entity.user.DepartmentUserEntity;
import com.yelink.dfs.open.v1.user.dto.DepartmentSelectDTO;
import com.yelink.dfs.open.v1.user.dto.DepartmentUpdateInsertDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-07 11:56
 */
public interface DepartmentService extends IService<DepartmentEntity> {

    /**
     * 获取部门树
     *
     * @return List<DepartmentEntity>
     */
    List<DepartmentEntity> getDepartmentTree();
    /**
     * 获取某一结点下的部门树
     * @param id 节点id
     * @return List<DepartmentEntity>
     */
    List<DepartmentEntity> getDepartmentTreeById(Integer id);
    /**
     * 删除部门
     *
     * @param id
     * @param deleteChildren
     */
    void removeEntityById(Integer id, Boolean deleteChildren);

    /**
     * 获取属于该部门的成员
     *
     * @param id 部门id
     * @return 用户列表
     */
    List<DepartmentUserEntity> selectMemberByDepartmentId(Integer id);

    /**
     * 添加部门
     */
    DepartmentEntity saveEntity(DepartmentEntity departmentEntity);

    /**
     * 编辑部门
     *
     * @param departmentEntity
     * @param username
     * @return
     */
    DepartmentEntity updateDepartment(DepartmentEntity departmentEntity, String username);

    /**
     * 查询部门及部门负责人
     *
     * @param departmentSelectDTO
     * @return
     */
    Page<DepartmentEntity> getList(DepartmentSelectDTO departmentSelectDTO);

    /**
     * 获取用户所在的部门列表
     *
     * @param username 用户编码
     * @return 部门列表
     */
    List<DepartmentEntity> selectList(String username);

    /**
     * 新增-更新部门
     *
     * @param dto
     */
    void upsert(DepartmentUpdateInsertDTO dto);
}
