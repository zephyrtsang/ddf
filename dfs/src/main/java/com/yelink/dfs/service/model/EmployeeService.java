package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.EmployeeEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-02 12:14
 */
public interface EmployeeService extends IService<EmployeeEntity> {
    /**
     * 分页（可不分页）查询所有员工
     *
     * @param name
     * @param jobNumber
     * @param current
     * @param pageSize
     * @return
     */
    Page getList(String name, String jobNumber, Integer current, Integer pageSize);


    /**
     * 查询id是否存在
     *
     * @param id
     * @return
     */
    boolean empdIsExist(Integer id);


    /**
     * 获取员工详细信息
     *
     * @param id
     * @return
     */
    EmployeeEntity getEmpById(Integer id);

    /**
     * 添加员工
     *
     * @param entity
     * @return
     */
    boolean add(EmployeeEntity entity);

    /**
     * 修改
     *
     * @param entity
     * @return
     */
    boolean upById(EmployeeEntity entity);
}
