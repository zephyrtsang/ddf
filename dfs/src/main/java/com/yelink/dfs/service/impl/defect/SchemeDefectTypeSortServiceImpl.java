package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.scheme.SchemeTypeEnum;
import com.yelink.dfs.entity.defect.SchemeDefectTypeSortEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortElementVO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortVO;
import com.yelink.dfs.mapper.defect.SchemeDefectTypeSortMapper;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.defect.SchemeDefectTypeSortService;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.CommonUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class SchemeDefectTypeSortServiceImpl extends ServiceImpl<SchemeDefectTypeSortMapper, SchemeDefectTypeSortEntity> implements SchemeDefectTypeSortService {
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    @Lazy
    private DefectSchemeService defectSchemeService;

    @Resource
    @Lazy
    private MaintainSchemeService maintainSchemeService;

    @Override
    public List<SchemeDefectTypeSortElementVO> listBySchemeId(Integer schemeId, String schemeType) {
        // 查定义的类型
        String dictCode = SchemeTypeEnum.getDictCode(schemeType);
        List<TypeEnumDTO> typeList = baseTypeService.getTypeList(dictCode, null);
        if(CollectionUtils.isEmpty(typeList)) {
            return Collections.emptyList();
        }
        // 查方案下的不良定义排序（按类型）
        LambdaQueryWrapper<SchemeDefectTypeSortEntity> queryWrapper = Wrappers.lambdaQuery(SchemeDefectTypeSortEntity.class)
                .eq(SchemeDefectTypeSortEntity::getSchemeId, schemeId)
                .eq(SchemeDefectTypeSortEntity::getSchemeType, schemeType);
        List<SchemeDefectTypeSortEntity> sortList = baseMapper.selectList(queryWrapper);
        Map<String, SchemeDefectTypeSortEntity> sortMap = sortList.stream().collect(Collectors.toMap(SchemeDefectTypeSortEntity::getDefectType, Function.identity()));

        // 返回构造
        return typeList.stream().map(e -> {
                    SchemeDefectTypeSortEntity sortEntity = sortMap.get(e.getCode());
                    SchemeDefectTypeSortElementVO.SchemeDefectTypeSortElementVOBuilder rBuilder = SchemeDefectTypeSortElementVO.builder()
                            .defectType(e.getCode())
                            .defectName(e.getName());
                    if(null != sortEntity) {
                        rBuilder
                                // 排序字段seq可为null
                                .seq(sortEntity.getSeq())
                                .id(sortEntity.getId());
                    }
                    return rBuilder.build();
            })
                // 从小到大, null值排最后
                .sorted(Comparator.comparing(
                        SchemeDefectTypeSortElementVO::getSeq,
                        Comparator.nullsLast(Integer::compareTo)))
                .collect(Collectors.toList());
    }

    @Override
    public List<SchemeDefectTypeSortElementVO> getDefectTypeSortList(Integer schemeId, String schemeType, Set<String> typeSet) {
        // 只有方案涉及到的类型才返回
        List<SchemeDefectTypeSortElementVO> source = listBySchemeId(schemeId, schemeType);

        // 有id的排前面， 没有id的排后面
        return source.stream()
                .filter(e -> typeSet.contains(e.getDefectType()))
                .sorted(Comparator.comparing(
                        SchemeDefectTypeSortElementVO::getId,
                        Comparator.nullsLast(Integer::compareTo)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(SchemeDefectTypeSortVO vo) {
        if(!vo.getAdd()) {
            checkScheme(vo.getSchemeId(), vo.getSchemeType());
            // 清空所有旧的
            removeBySchemeId(vo.getSchemeId(), vo.getSchemeType());
            if(CollectionUtils.isEmpty(vo.getList())) {
                return;
            }
        }
        // 赋予最新的
        List<SchemeDefectTypeSortEntity> saveList = vo.getList().stream()
                // 根据对象的不良类型去重
                .filter(CommonUtils.distinctPredicate(SchemeDefectTypeSortElementVO::getDefectType))
                .map(e -> SchemeDefectTypeSortEntity.builder()
                    .seq(e.getSeq())
                    .defectType(e.getDefectType())
                    .schemeId(vo.getSchemeId())
                    .schemeType(vo.getSchemeType())
                    .build())
                .collect(Collectors.toList());
        this.saveBatch(saveList);
    }

    private void checkScheme(Integer schemeId, String schemeType) {
        switch (SchemeTypeEnum.getByCode(schemeType)) {
            case DEFECT:
                if(null == defectSchemeService.getById(schemeId)) {
                    throw new ResponseException("找不到对应的质检方案");
                }
                break;
            case MAINTAIN:
                if(null == maintainSchemeService.getById(schemeId)) {
                    throw new ResponseException("找不到对应的质检方案");
                }
                break;
            default:
                throw new ResponseException(RespCodeEnum.REQUIRED_PARAMETERS_FAIL);
        }

    }


    @Override
    public void removeBySchemeId(Integer schemeId, String schemeType) {
        LambdaQueryWrapper<SchemeDefectTypeSortEntity> rmWrapper = Wrappers.lambdaQuery(SchemeDefectTypeSortEntity.class)
                .eq(SchemeDefectTypeSortEntity::getSchemeId, schemeId)
                .eq(SchemeDefectTypeSortEntity::getSchemeType, schemeType);
        this.remove(rmWrapper);
    }
}
