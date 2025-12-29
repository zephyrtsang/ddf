package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfscommon.constant.dfs.AuxiliartAttrValueStateEnum;
import com.yelink.dfs.entity.product.dto.AuxiliaryAttrValueSelectDTO;
import com.yelink.dfs.mapper.product.AuxiliaryAttrValueMapper;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrValueQueryDTO;
import com.yelink.dfs.service.product.AuxiliaryAttrValueService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
@AllArgsConstructor
public class AuxiliaryAttrValueServiceImpl extends ServiceImpl<AuxiliaryAttrValueMapper, AuxiliaryAttrValueEntity> implements AuxiliaryAttrValueService {

    /**
     * 查询特征值列表
     *
     * @param valueDTO
     * @return
     */
    @Override
    public List<AuxiliaryAttrValueEntity> getList(AuxiliaryAttrValueSelectDTO valueDTO) {
        String auxiliaryAttrCode = valueDTO.getAuxiliaryAttrCode();
        Integer state = valueDTO.getState();
        String valueCode = valueDTO.getValueCode();
        String valueName = valueDTO.getValueName();
        return this.lambdaQuery()
                .in(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, Arrays.asList(auxiliaryAttrCode.split(Constants.SEP)))
                .eq(state != null, AuxiliaryAttrValueEntity::getState, state)
                .like(valueCode != null, AuxiliaryAttrValueEntity::getValueCode, valueCode)
                .like(valueName != null, AuxiliaryAttrValueEntity::getValueName, valueName)
                .list();
    }

    @Override
    public void add(AuxiliaryAttrEntity entity) {
        // 删除特征值
        this.lambdaUpdate().eq(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, entity.getAuxiliaryAttrCode()).remove();
        List<AuxiliaryAttrValueEntity> valueEntities = entity.getValueEntities();
        if (CollectionUtils.isEmpty(valueEntities)) {
            throw new ResponseException("特征值列表不能为空");
        }
        for (AuxiliaryAttrValueEntity valueEntity : valueEntities) {
            valueEntity.setId(null);
            if (StringUtils.isBlank(valueEntity.getValueCode())) {
                valueEntity.setValueCode(UUID.randomUUID().toString());
            }
            valueEntity.setAuxiliaryAttrCode(entity.getAuxiliaryAttrCode());
            valueEntity.setCreateBy(entity.getUpdateBy());
            valueEntity.setUpdateBy(entity.getUpdateBy());
            valueEntity.setCreateTime(new Date());
            valueEntity.setUpdateTime(new Date());
            if (valueEntity.getState() == null) {
                valueEntity.setState(AuxiliartAttrValueStateEnum.DISPLAY.getCode());
            }
        }
        // 同个属性项，属性值和名称不能重复
        checkRepeat(valueEntities);
        this.saveBatch(valueEntities);
    }


    /**
     * 同个属性项，属性值和名称不能重复
     */
    private void checkRepeat(List<AuxiliaryAttrValueEntity> valueEntities) {
        valueEntities.stream()
                .collect(Collectors.groupingBy(AuxiliaryAttrValueEntity::getValueCode))
                .forEach((schemeCode, list) -> {
                    if (list.size() > 1) {
                        throw new ResponseException(RespCodeEnum.AUXILIARY_ATTR_VALUE_CODE_REPEAT);
                    }
                });
        valueEntities.stream()
                .collect(Collectors.groupingBy(AuxiliaryAttrValueEntity::getValueName))
                .forEach((schemeCode, list) -> {
                    if (list.size() > 1) {
                        throw new ResponseException(RespCodeEnum.AUXILIARY_ATTR_VALUE_NAME_REPEAT);
                    }
                });
        // 特征值编码全局唯一
        List<String> valueList = new ArrayList<>();
        valueEntities.forEach(o -> {
            String valueCode = o.getValueCode();
            Long count = this.lambdaQuery().eq(AuxiliaryAttrValueEntity::getValueCode, o.getValueCode()).count();
            if (count > 0) {
                valueList.add(valueCode);
            }
        });
        if (!org.springframework.util.CollectionUtils.isEmpty(valueList)) {
            throw new ResponseException("特征值编码已存在：" + String.join(Constants.SEP, valueList));
        }
    }

    @Override
    public Page<AuxiliaryAttrValueEntity> getList2(AuxiliaryAttrValueQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<AuxiliaryAttrValueEntity> page = this.baseMapper.getList(sql, dto.getPage());
        return page;
    }

}
