package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.defect.MaintainSchemeFaultEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.mapper.defect.MaintainFaultTypeDefineMapper;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfs.service.defect.MaintainSchemeFaultService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Description:故障类型定义实现类
 * @Author: SQ
 * @Date: 2022/4/19 17:19
 * @Version:1.0
 */
@Service
@Slf4j
public class MaintainFaultTypeDefineServiceImpl extends ServiceImpl<MaintainFaultTypeDefineMapper, MaintainFaultTypeDefineEntity> implements MaintainFaultTypeDefineService {
    @Autowired
    private  SysUserService sysUserService;
    @Autowired
    private  MaintainSchemeFaultService maintainSchemeFaultService;

    @Override
    public Page<MaintainFaultTypeDefineEntity> getList(Integer pageSize, Integer currentPage, String name) {
        LambdaQueryWrapper<MaintainFaultTypeDefineEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, MaintainFaultTypeDefineEntity::getMaintainFaultName, name);
        wrapper.orderByDesc(MaintainFaultTypeDefineEntity::getId);
        Page<MaintainFaultTypeDefineEntity> page = new Page<>();
        if (pageSize == null || currentPage == null) {
            List<MaintainFaultTypeDefineEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(currentPage, pageSize), wrapper);
        }
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            page.getRecords().forEach(this::showStateAndName);
        }
        return page;
    }

    private void showStateAndName(MaintainFaultTypeDefineEntity maintainFaultTypeDefineEntity) {
        //创建人
        maintainFaultTypeDefineEntity.setCreateUserName(Optional.ofNullable(sysUserService.getNicknameByUsername(maintainFaultTypeDefineEntity.getCreateBy())).orElse(maintainFaultTypeDefineEntity.getCreateBy()));
        //修改人
        maintainFaultTypeDefineEntity.setUpdateUserName(Optional.ofNullable(sysUserService.getNicknameByUsername(maintainFaultTypeDefineEntity.getUpdateBy())).orElse(maintainFaultTypeDefineEntity.getUpdateBy()));
    }

    @Override
    public Boolean add(MaintainFaultTypeDefineEntity entity) {
        // 判断故障类型代号是否重复
        QueryWrapper<MaintainFaultTypeDefineEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, entity.getMaintainFaultCode());
        MaintainFaultTypeDefineEntity maintainFaultTypeDefineEntity = this.getOne(queryWrapper);
        if (maintainFaultTypeDefineEntity != null) {
            throw new ResponseException(RespCodeEnum.FAULT_TYPE_DEFINE_CODE);
        }
        return this.save(entity);
    }

    @Override
    public Boolean edit(MaintainFaultTypeDefineEntity entity) {
        QueryWrapper<MaintainFaultTypeDefineEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, entity.getMaintainFaultCode());
        long count = this.count(queryWrapper);
        if (count > 1) {
            throw new ResponseException(RespCodeEnum.FAULT_TYPE_DEFINE_CODE);
        }
        return this.updateById(entity);
    }

    @Override
    public void delete(Integer id) {
        // 查询
        List<MaintainSchemeFaultEntity> entities = maintainSchemeFaultService.getById(id);
        if (!CollectionUtils.isEmpty(entities)) {
            throw new ResponseException(RespCodeEnum.FAULT_TYPE_DEFINE_CODE_USED);
        }
        this.removeById(id);
    }

    @Override
    public List<TypeEnumDTO> listFaultTypes() {
        List<MaintainFaultTypeDefineEntity> list = this.list();
        List<TypeEnumDTO> typeEnumDTOS = new ArrayList<>();
        // 将数据组装成前台需要的数据
        list.forEach(maintainFaultTypeDefineEntity -> {
            TypeEnumDTO typeEnumDTO = TypeEnumDTO.builder().code(maintainFaultTypeDefineEntity.getMaintainFaultCode())
                    .name(maintainFaultTypeDefineEntity.getMaintainFaultName())
                    .build();
            typeEnumDTOS.add(typeEnumDTO);
        });
        return typeEnumDTOS;
    }

    /**
     * 根据codes获取names
     *
     * @param codes
     * @return
     */
    @Override
    public String getNameBycode(String codes) {
        if (StringUtils.isEmpty(codes)) {
            return null;
        }
        StringBuilder names = new StringBuilder();
        for (String code : codes.split(Constant.SEP)) {
            LambdaQueryWrapper<MaintainFaultTypeDefineEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, code).last("limit 1");
            MaintainFaultTypeDefineEntity maintainFaultTypeDefineEntity = this.getOne(lambdaQueryWrapper);
            if (StringUtils.isNotBlank(names.toString())) {
                names.append(Constant.SEP);
            }
            if (maintainFaultTypeDefineEntity != null) {
                names.append(maintainFaultTypeDefineEntity.getMaintainFaultName());
            }
        }
        return names.toString();
    }

    @Override
    public MaintainFaultTypeDefineEntity getEntityByCode(String code) {
        LambdaQueryWrapper<MaintainFaultTypeDefineEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, code);
        return this.getOne(queryWrapper);
    }
}
