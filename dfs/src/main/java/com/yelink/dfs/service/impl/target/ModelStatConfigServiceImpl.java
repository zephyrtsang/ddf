package com.yelink.dfs.service.impl.target;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.target.ModelStatConfigItemSchemeEnum;
import com.yelink.dfs.constant.target.ModelStatConfigSchemeEnum;
import com.yelink.dfs.constant.target.ModelStatConfigSituationEnum;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.target.ModelStatConfigEntity;
import com.yelink.dfs.entity.target.dto.ModelStatConfigEditDTO;
import com.yelink.dfs.entity.target.vo.ModelStatConfigPreviewVO;
import com.yelink.dfs.entity.target.vo.ModelStatConfigVO;
import com.yelink.dfs.mapper.target.ModelStatConfigMapper;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.ModelStatConfigService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 *
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class ModelStatConfigServiceImpl extends ServiceImpl<ModelStatConfigMapper, ModelStatConfigEntity> implements ModelStatConfigService {

    @Resource
    private ModelService modelService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(ModelStatConfigEditDTO dto) {
        // 校验
        checkScheme(dto);
        // 模型需要是line或者device
        ModelEntity model = modelService.getById(dto.getModelId());
        if(model == null) {
            throw new ResponseException(String.format("不存在modelId=%s的配置", dto.getModelId()));
        }
        ModelEnum modelEnum = ModelEnum.getByType(model.getType());
        if(!(ModelEnum.LINE == modelEnum || ModelEnum.DEVICE == modelEnum)) {
            throw new ResponseException("模型类型需要为'设备'或'产线'");
        }

        ModelStatConfigEntity config = BeanUtil.copyProperties(dto, ModelStatConfigEntity.class);
        ModelStatConfigEntity old = lambdaQuery().eq(ModelStatConfigEntity::getModelId, config.getModelId()).one();
        if(old != null) {
            config.setId(old.getId());
        }
        saveOrUpdate(config);
    }

    private static void checkScheme(ModelStatConfigEditDTO dto) {
        ModelStatConfigSchemeEnum scheme = ModelStatConfigSchemeEnum.fromCode(dto.getScheme());
        if(scheme == null) {
            throw new ResponseException("[配置方案]有误");
        }
        ModelStatConfigItemSchemeEnum produceScheme = ModelStatConfigItemSchemeEnum.fromCode(dto.getProduceScheme());
        if(produceScheme == null) {
            throw new ResponseException("[产出数方案]有误");
        }
        ModelStatConfigItemSchemeEnum unqualifiedScheme = ModelStatConfigItemSchemeEnum.fromCode(dto.getUnqualifiedScheme());
        if(unqualifiedScheme == null) {
            throw new ResponseException("[不良数方案]有误");
        }
        long count = Stream.of(produceScheme, unqualifiedScheme).map(CommonEnumInterface::getCode).distinct().count();
        if(count > 1) {
            if(scheme != ModelStatConfigSchemeEnum.DIY) {
                throw new ResponseException("子项全部不同时, [配置方案]应为自定义");
            }
        }else {
            if(!Objects.equals(scheme.getCode(), produceScheme.getCode())) {
                throw new ResponseException("子项全部相同时, [配置方案]应完全一致");
            }
        }
    }

    @Override
    public ModelStatConfigVO detail(Integer modelId) {
        ModelStatConfigEntity one = lambdaQuery().eq(ModelStatConfigEntity::getModelId, modelId).one();
        if(one == null) {
            return null;
        }
        ModelStatConfigVO result = BeanUtil.copyProperties(one, ModelStatConfigVO.class);
        result.setSchemeName(Optional.ofNullable(ModelStatConfigSchemeEnum.fromCode(result.getScheme())).map(ModelStatConfigSchemeEnum::getName).orElse(null));
        result.setUnqualifiedSchemeName(Optional.ofNullable(ModelStatConfigItemSchemeEnum.fromCode(result.getUnqualifiedScheme())).map(ModelStatConfigItemSchemeEnum::getName).orElse(null));
        result.setProduceSchemeName(Optional.ofNullable(ModelStatConfigItemSchemeEnum.fromCode(result.getProduceScheme())).map(ModelStatConfigItemSchemeEnum::getName).orElse(null));
        return result;
    }

    @Override
    public ModelStatConfigPreviewVO preview() {
        String lineType = ModelEnum.LINE.getType();
        String deviceType = ModelEnum.DEVICE.getType();
        List<ModelEntity> allModels = modelService.lambdaQuery().in(ModelEntity::getType, lineType, deviceType).list();

        Map<Integer, ModelStatConfigEntity> modelIdConfigMap = list().stream().collect(Collectors.toMap(ModelStatConfigEntity::getModelId, Function.identity()));
        // 按照类型分组
        Map<String, List<ModelEntity>> typeModelsMap = allModels.stream().collect(Collectors.groupingBy(ModelEntity::getType));
        List<ModelStatConfigPreviewVO.Item> lines = getPreviewItems(lineType, modelIdConfigMap, typeModelsMap);
        List<ModelStatConfigPreviewVO.Item> devices = getPreviewItems(deviceType, modelIdConfigMap, typeModelsMap);
        return ModelStatConfigPreviewVO.builder()
                .lines(lines)
                .device(devices)
                .build();
    }

    private static List<ModelStatConfigPreviewVO.Item> getPreviewItems(String modelType, Map<Integer, ModelStatConfigEntity> modelIdConfigMap, Map<String, List<ModelEntity>> typeModelsMap) {
        List<ModelEntity> models = typeModelsMap.getOrDefault(modelType, Collections.emptyList());
        return models.stream().map(e -> {
            boolean has = modelIdConfigMap.containsKey(e.getId());
            return ModelStatConfigPreviewVO.Item.builder()
                    .modelId(e.getId())
                    .modelName(e.getName())
                    .configSituation(ModelStatConfigSituationEnum.getNameByFlag(has))
                    .build();
        }).collect(Collectors.toList());
    }
}
