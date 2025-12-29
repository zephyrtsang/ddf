package com.yelink.dfs.service.impl.aql;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.aql.AqlScopeEnum;
import com.yelink.dfs.constant.aql.AqlVauleEnum;
import com.yelink.dfs.entity.aql.AqlContrastEntity;
import com.yelink.dfs.entity.aql.AqlStandardEntity;
import com.yelink.dfs.entity.aql.dto.AqlAcReDTO;
import com.yelink.dfs.mapper.aql.AqlStandardMapper;
import com.yelink.dfs.service.aql.AqlContrastService;
import com.yelink.dfs.service.aql.AqlService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Objects;

/**
 * Service
 *
 * @author Chensn
 * @Date 2023-05-21 19:23
 */
@Slf4j
@Service
@AllArgsConstructor
public class AqlServiceImpl extends ServiceImpl<AqlStandardMapper, AqlStandardEntity> implements AqlService {

    private AqlContrastService aqlContrastService;

    @Override
    public AqlAcReDTO judgePass(Integer scopeNum, Integer unqualified, String inspectionLevel, Double aqlValue,
                                Integer type, Integer batch) {
        String scopeCode = AqlScopeEnum.getCodeByValue(scopeNum);
        AqlContrastEntity aqlContrastEntity = aqlContrastService.getByScopeCode(scopeCode);
        if (Objects.isNull(aqlContrastEntity)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_AQL);
        }
        String sampleCode = (String) getValue(inspectionLevel, aqlContrastEntity);
        LambdaQueryWrapper<AqlStandardEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AqlStandardEntity::getSampleCode, sampleCode)
                .eq(AqlStandardEntity::getType, type)
                .eq(AqlStandardEntity::getBatch, batch);
        AqlStandardEntity aqlStandardEntity = this.getOne(queryWrapper);
        List<String> aqlFields = AqlVauleEnum.getCodesByValue(aqlValue);
        if (aqlStandardEntity == null || CollectionUtils.isEmpty(aqlFields)) {
            return null;
        }
        Integer ac = (Integer) getValue(aqlFields.get(0), aqlStandardEntity);
        Integer re = (Integer) getValue(aqlFields.get(1), aqlStandardEntity);
        Boolean isPass = null;
        // 合格判定
        if (unqualified != null && ac != null) {
            isPass = ac >= unqualified;
        }
        return AqlAcReDTO.builder().ac(ac).re(re).isPass(isPass).sampleNum(aqlStandardEntity.getSampleNum()).build();
    }

    private static <T> Object getValue(String f, T t) {
        try {
            BeanInfo beanInfo = Introspector.getBeanInfo(t.getClass());
            PropertyDescriptor[] descriptors = beanInfo.getPropertyDescriptors();
            for (PropertyDescriptor descriptor : descriptors) {
                if (descriptor.getName().equals(f)) {
                    return descriptor.getReadMethod().invoke(t);
                }
            }
        } catch (IntrospectionException | IllegalAccessException | InvocationTargetException e) {
            log.error("", e);
        }
        return null;
    }

}
