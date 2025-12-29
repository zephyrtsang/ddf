package com.yelink.dfs.service.impl.model;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.user.SkillLevelEnum;
import com.yelink.dfs.entity.model.EmployeeEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.mapper.model.EmployeeMapper;
import com.yelink.dfs.service.model.EmployeeService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-02 12:14
 */
@Service
@AllArgsConstructor
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, EmployeeEntity> implements EmployeeService {

    private EmployeeMapper employeeMapper;
    private FacilitiesService facilitiesService;

    @Override
    public Page getList(String name, String jobNumber, Integer current, Integer pageSize) {
        QueryWrapper<EmployeeEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<EmployeeEntity> lambda = queryWrapper.lambda();
        WrapperUtil.like(lambda, EmployeeEntity::getJobNumber, jobNumber);
        WrapperUtil.like(lambda, EmployeeEntity::getName, name);
        lambda.orderByDesc(EmployeeEntity::getId);
        Page<EmployeeEntity> page = new Page<>(current, pageSize);
        page = employeeMapper.selectPage(page, queryWrapper);
        return page;

    }


    @Override
    public boolean empdIsExist(Integer id) {
        EmployeeEntity entity = employeeMapper.selectById(id);
        if (entity != null) {
            return true;
        } else {
            return false;
        }
    }


    @Override
    public EmployeeEntity getEmpById(Integer id) {
        EmployeeEntity employeeEntity = employeeMapper.selectById(id);
        FacilitiesEntity facilitiesEntity = facilitiesService.getById(employeeEntity.getFid());
        employeeEntity.setLevelName(SkillLevelEnum.getNameByCode(employeeEntity.getSkillLevel()));

        updateById(employeeEntity);
        return employeeEntity;
    }

    @Override
    public boolean add(EmployeeEntity entity) {
        save(entity);
        entity.setLevelName(SkillLevelEnum.getNameByCode(entity.getSkillLevel()));
        updateById(entity);
        return true;
    }

    @Override
    public boolean upById(EmployeeEntity entity) {
        updateById(entity);
        entity.setLevelName(SkillLevelEnum.getNameByCode(entity.getSkillLevel()));
        updateById(entity);
        return true;
    }

}
