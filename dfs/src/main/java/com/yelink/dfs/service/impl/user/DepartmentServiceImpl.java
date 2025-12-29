package com.yelink.dfs.service.impl.user;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.DepartmentEntity;
import com.yelink.dfs.entity.user.DepartmentUserEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.user.DepartmentMapper;
import com.yelink.dfs.open.v1.user.dto.DepartmentSelectDTO;
import com.yelink.dfs.open.v1.user.dto.DepartmentUpdateInsertDTO;
import com.yelink.dfs.service.user.DepartmentService;
import com.yelink.dfs.service.user.DepartmentUserService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-07 11:56
 */
@Service
@AllArgsConstructor
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, DepartmentEntity> implements DepartmentService {

    private SysUserService sysUserService;
    private DepartmentUserService departmentUserService;


    @Override
    public Page<DepartmentEntity> getList(DepartmentSelectDTO dto) {
        LambdaQueryWrapper<DepartmentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getDepartmentName()), DepartmentEntity::getDepartmentName, dto.getDepartmentName())
                .eq(StringUtils.isNotBlank(dto.getResponsibleName()), DepartmentEntity::getResponsibleName, dto.getResponsibleName())
                .in(!CollectionUtils.isEmpty(dto.getDepartmentCodes()), DepartmentEntity::getDepartmentCode, dto.getDepartmentCodes())
        ;

        Page<DepartmentEntity> page;
        if (dto.getCurrent() != null && dto.getSize() != null) {
            page = page(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        } else {
            List<DepartmentEntity> result = list(wrapper);
            page = new Page<>(1, result.size(), result.size());
            page.setRecords(result);
        }
        for (DepartmentEntity departmentEntity : page.getRecords()) {
            departmentEntity.setResponsibleName(sysUserService.getNicknameByUsername(departmentEntity.getResponsibleName()));
        }
        return page;
    }

    @Override
    public List<DepartmentEntity> selectList(String username) {
        SysUserEntity userEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, username).one();
        if (Objects.isNull(userEntity)) {
            return new ArrayList();
        }
        List<String> departmentIds = departmentUserService.lambdaQuery().eq(DepartmentUserEntity::getUserId, userEntity.getId())
                .list().stream()
                .map(DepartmentUserEntity::getDepartmentId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(departmentIds)) {
            return new ArrayList();
        }
        return this.lambdaQuery().in(DepartmentEntity::getDepartmentId, departmentIds).list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsert(DepartmentUpdateInsertDTO dto) {
        DepartmentEntity entity = JacksonUtil.convertObject(dto, DepartmentEntity.class);
        Date now = new Date();
        DepartmentEntity one = this.lambdaQuery().eq(DepartmentEntity::getDepartmentCode, dto.getDepartmentCode()).one();
        if (StringUtils.isBlank(dto.getPcode())) {
            entity.setPid(0);
        } else {
            DepartmentEntity parent = this.lambdaQuery()
                    .select(DepartmentEntity::getDepartmentId)
                    .eq(DepartmentEntity::getDepartmentCode, dto.getPcode()).one();
            entity.setPid(parent == null ? null : parent.getDepartmentId());
        }
        if (one == null) {
            //新增
            entity.setUpdateTime(entity.getUpdateTime() == null ? now : entity.getUpdateTime());
            entity.setCreateTime(entity.getCreateTime() == null ? now : entity.getCreateTime());
            saveEntity(entity);
        } else {
            //更新
            FieldUtil.copyValueTo(one, entity);
            updateDepartment(entity, entity.getUpdateBy());
        }
    }

    @Override
    public List<DepartmentEntity> getDepartmentTree() {
        List<DepartmentEntity> departmentEntities = this.lambdaQuery().eq(DepartmentEntity::getPid, 0).list();
        getChildByList(departmentEntities);
        return departmentEntities;
    }

    @Override
    public List<DepartmentEntity> getDepartmentTreeById(Integer id) {
        List<DepartmentEntity> departmentEntities = this.lambdaQuery().eq(DepartmentEntity::getPid, id).list();
        getChildByList(departmentEntities);
        return departmentEntities;
    }

    /**
     * 获取子节点数据
     */
    private void getChildByList(List<DepartmentEntity> departmentEntities) {
        for (DepartmentEntity departmentEntity : departmentEntities) {
            // 获取人名
            showPersonName(departmentEntity);
            List<DepartmentEntity> childList = this.lambdaQuery().eq(DepartmentEntity::getPid, departmentEntity.getDepartmentId()).list();
            departmentEntity.setLabel(departmentEntity.getDepartmentName());
            departmentEntity.setValue(departmentEntity.getDepartmentId());
            // 用于前端展示
            if (childList.size() == 0) {
                departmentEntity.setChildren(null);
            } else {
                departmentEntity.setChildren(childList);
            }
            // 获取人名
            Optional.of(childList).ifPresent(departmentEntities1 -> getChildByList(childList));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEntityById(Integer id, Boolean deleteChildren) {
        //递归删除子节点
        deleteChild(id, deleteChildren);
    }

    /**
     * 判断是否关联用户，如果关联，则删除失败
     */
    private void isRelatedUser(Integer id) {
        LambdaQueryWrapper<DepartmentUserEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DepartmentUserEntity::getDepartmentId, id);
        if (departmentUserService.count(qw) > 0) {
            DepartmentEntity entity = getById(id);
            ResponseException responseException = new ResponseException(entity.getDepartmentName() + RespCodeEnum.DEPARTMENT_EXIST_RELATE_USER.getMsgDes());
            responseException.setCode(RespCodeEnum.DEPARTMENT_EXIST_RELATE_USER.getMsgCode());
            throw responseException;
        }
    }

    @Override
    public List<DepartmentUserEntity> selectMemberByDepartmentId(Integer departmentId) {
        List<DepartmentUserEntity> departmentUserEntities = departmentUserService.lambdaQuery().eq(DepartmentUserEntity::getDepartmentId, departmentId).list();
        for (DepartmentUserEntity departmentUserEntity : departmentUserEntities) {
            SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getId, departmentUserEntity.getUserId()).one();
            if (Objects.isNull(sysUserEntity)) {
                continue;
            }
            departmentUserEntity.setUsername(sysUserEntity.getUsername());
            departmentUserEntity.setNickname(sysUserEntity.getNickname());
        }
        return departmentUserEntities;
    }

    @Override
    public DepartmentEntity saveEntity(DepartmentEntity departmentEntity) {
        if (StringUtils.isBlank(departmentEntity.getDepartmentCode())) {
            departmentEntity.setDepartmentCode(RandomUtil.randomString(10));
        }
        // 同一层级下部门名称不能相同
        repeatDepartmentNameJudge(departmentEntity);
        // 部门编码不能相同
        repeatDepartmentCodeJudge(departmentEntity);
        this.save(departmentEntity);
        return departmentEntity;
    }

    @Override
    public DepartmentEntity updateDepartment(DepartmentEntity departmentEntity, String username) {
        departmentEntity.setUpdateBy(username);
        departmentEntity.setUpdateTime(new Date());
        DepartmentEntity old = this.getById(departmentEntity.getDepartmentId());
        if (!old.getDepartmentName().equals(departmentEntity.getDepartmentName())) {
            // 同一层级下部门名称不能相同
            repeatDepartmentNameJudge(departmentEntity);
        }
        // 部门编码不能相同
        repeatDepartmentCodeJudge(departmentEntity);
        if (!this.updateById(departmentEntity)) {
            throw new ResponseException(RespCodeEnum.FAILED_TO_ADD_DEPARTMENT);
        }
        return departmentEntity;
    }

    /**
     * 部门编码校验
     */
    private void repeatDepartmentCodeJudge(DepartmentEntity departmentEntity) {
        // 编码不能重复
        if (StringUtils.isNotBlank(departmentEntity.getDepartmentCode())) {
            Long count = this.lambdaQuery()
                    .ne(DepartmentEntity::getDepartmentId, departmentEntity.getDepartmentId())
                    .eq(DepartmentEntity::getDepartmentCode, departmentEntity.getDepartmentCode())
                    .eq(DepartmentEntity::getPid, departmentEntity.getPid())
                    .count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.DEPARTMENT_CODE_REPEAT);
            }
        }
    }

    private void repeatDepartmentNameJudge(DepartmentEntity departmentEntity) {
        // 同一层级下部门名称不能相同
        LambdaQueryWrapper<DepartmentEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DepartmentEntity::getDepartmentName, departmentEntity.getDepartmentName())
                .eq(DepartmentEntity::getPid, departmentEntity.getPid());
        if (count(qw) > 0) {
            throw new ResponseException(RespCodeEnum.DEPARTMENT_NAME_REPEAT);
        }
    }

    /**
     * 删除子节点数据
     */
    private void deleteChild(Integer departmentId, boolean deleteChildren) {
        // 查询是否关联用户，如果关联，则删除失败
        isRelatedUser(departmentId);

        //查出子节点
        List<DepartmentEntity> list = this.lambdaQuery().eq(DepartmentEntity::getPid, departmentId).list();
        //不删除子节点的情况下需要判断是否存在子节点，存在则不允许删除
        if (!deleteChildren && !CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.EXIST_CHILDREN_DEPARTMENT);
        }
        //是否删除子节点
        if (deleteChildren) {
            for (DepartmentEntity departmentEntity : list) {
                deleteChild(departmentEntity.getDepartmentId(), true);
            }
        }

        this.removeById(departmentId);
    }

    /**
     * 获取中文名
     */
    private void showPersonName(DepartmentEntity departmentEntity) {
        String responsibleName = departmentEntity.getResponsibleName();
        SysUserEntity responsibleUser = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, responsibleName).one();
        departmentEntity.setNickName(responsibleUser != null ? responsibleUser.getNickname() : null);
    }
}
