package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.target.TargetDataTypeEnum;
import com.yelink.dfs.constant.target.TargetOperatorEnum;
import com.yelink.dfs.constant.target.TargetSymbolEnum;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetStatusFormulaEntity;
import com.yelink.dfs.mapper.target.TargetModelMapper;
import com.yelink.dfs.mapper.target.TargetStatusFormulaMapper;
import com.yelink.dfs.service.target.TargetStatusFormulaService;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author yangyang
 * @Date 2022/1/21 12:23
 */
@Slf4j
@Service
public class TargetStatusFormulaServiceImpl extends ServiceImpl<TargetStatusFormulaMapper, TargetStatusFormulaEntity> implements TargetStatusFormulaService {

    @Resource
    private TargetStatusFormulaMapper targetStatusFormulaMapper;
    @Resource
    private TargetModelMapper targetModelMapper;
    @Lazy
    @Resource
    private TargetStatusFormulaServiceImpl targetStatusFormulaService;


    @Override
    public void removeByTargetId(Integer modelId) {
        UpdateWrapper<TargetStatusFormulaEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(TargetStatusFormulaEntity::getModelId, modelId);
        remove(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveTargetStatusFormulaEntity(List<TargetStatusFormulaEntity> targetStatusFormulaList) {
        Integer modelId = targetStatusFormulaList.get(0).getModelId();
        Integer targetDeviceStatus = targetStatusFormulaList.get(0).getTargetDeviceStatus();
        //根据modelId和状态删除指标模型与配置状态公式的关联表
        this.removeByTargetIdAndStatus(modelId, targetDeviceStatus);
        List<TargetStatusFormulaEntity> targetStatusFormulaEntityList = targetStatusFormulaList.stream()
//                .filter(targetStatusFormulaEntity -> {
//                    Double targetValueTwo = targetStatusFormulaEntity.getTargetValueTwo();
//                    Double targetValueOne = targetStatusFormulaEntity.getTargetValueOne();
//                    //判断运算符为介于时，值1和值2是否满足值1<值2
//                    if (targetStatusFormulaEntity.getOperator().equals(TargetOperatorEnum.BETWEEN.getCode())
//                            || targetStatusFormulaEntity.getOperator().equals(TargetOperatorEnum.BETWEEN_EX.getCode())) {
//                        if (targetValueOne > targetValueTwo) {
//                            throw new ResponseException(RespCodeEnum.ONE_VALUE_SMALL_TWO);
//                        }
//                    }
//                    return true;
//                })
                .distinct().collect(Collectors.toList());
        this.saveBatch(targetStatusFormulaEntityList);
        return getTargetStatusFormula(targetStatusFormulaEntityList);
    }

    /**
     * 通过模型id和状态删除对应的指标
     *
     * @param modelId
     * @param targetDeviceStatus
     */
    private void removeByTargetIdAndStatus(Integer modelId, Integer targetDeviceStatus) {
        UpdateWrapper<TargetStatusFormulaEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(TargetStatusFormulaEntity::getModelId, modelId);
        updateWrapper.lambda().eq(TargetStatusFormulaEntity::getTargetDeviceStatus, targetDeviceStatus);
        remove(updateWrapper);
    }


    /**
     * 通过list中的对象拼接出状态公式
     *
     * @param runList
     * @return
     */
    private String getTargetStatusFormula(List<TargetStatusFormulaEntity> runList) {
        String targetStatusFormula = null;
        for (TargetStatusFormulaEntity targetStatusFormulaEntity : runList) {
            //关联方式(and或or)list中若有多条数据，默认是and
            //输入值1
            String targetValueOne = targetStatusFormulaEntity.getTargetValueOne();
            //输入值2
            String targetValueTwo = targetStatusFormulaEntity.getTargetValueTwo();
            //指标名称
            String targetName1 = targetStatusFormulaEntity.getTargetName();
            //判断运算符是否为 介于(包含边界) 或 介于(不包含边界)
            if (targetStatusFormulaEntity.getOperator().equals(TargetOperatorEnum.BETWEEN.getCode())) {
                StringBuffer stringBuffer1 = new StringBuffer();
                //拼接状态公式
                targetStatusFormula = getTargetStatusFormalByBetween(targetStatusFormula, targetStatusFormulaEntity,
                        targetValueOne, targetValueTwo, targetName1, stringBuffer1, TargetOperatorEnum.SMALL_EQUAL);
            } else if (targetStatusFormulaEntity.getOperator().equals(TargetOperatorEnum.BETWEEN_EX.getCode())) {
                StringBuffer stringBuffer2 = new StringBuffer();
                //拼接状态公式
                targetStatusFormula = getTargetStatusFormalByBetween(targetStatusFormula, targetStatusFormulaEntity,
                        targetValueOne, targetValueTwo, targetName1, stringBuffer2, TargetOperatorEnum.SMALL);
            } else {
                //状态公式(前一个的状态公式+指标名称+运算符+输入值1)
                StringBuilder stringBuffer2 = new StringBuilder();
                targetStatusFormula = stringBuffer2
                        .append(targetStatusFormula)
                        .append(" ")
                        .append(targetName1)
                        .append(" ")
                        .append(targetStatusFormulaEntity.getOperator())
                        .append(" ")
                        .append(targetValueOne)
                        .append(" ")
                        .append(targetStatusFormulaEntity.getTargetRelation())
                        .append(" ").toString();
            }
        }
        if (runList.size() > 1) {
            //多个指标，最后一条数据，连接符号前端默认返回and，截取最后的and
            return targetStatusFormula.substring(0, targetStatusFormula.length() - TargetSymbolEnum.AND.getCode().length() - 1)
                    .replace("null ", "");
        } else {
            return targetStatusFormula.substring(0, targetStatusFormula.length() - 1)
                    .replace("null ", "");
        }
    }

    /**
     * 拼接状态公式
     *
     * @param targetStatusFormulaEntity
     * @param targetValueOne
     * @param targetValueTwo
     * @param targetName1
     * @param stringBuffer1
     * @param smallEqual
     * @return
     */
    private String getTargetStatusFormalByBetween(String targetStatusFormula, TargetStatusFormulaEntity targetStatusFormulaEntity,
                                                  String targetValueOne, String targetValueTwo, String targetName1,
                                                  StringBuffer stringBuffer1, TargetOperatorEnum smallEqual) {
        targetStatusFormula = stringBuffer1
                .append(targetStatusFormula)
                .append(" ")
                .append(targetValueOne)
                .append(" ")
                .append(smallEqual.getCode())
                .append(" ")
                .append(targetName1)
                .append(" ")
                .append(smallEqual.getCode())
                .append(" ")
                .append(targetValueTwo)
                .append(" ")
                .append(targetStatusFormulaEntity.getTargetRelation())
                .append(" ").toString();
        return targetStatusFormula;
    }

    @Override
    public List<TargetStatusFormulaEntity> getStatusFormulaEntityByIdAndStatus(int statusCode, Integer modelId) {
        LambdaQueryWrapper<TargetStatusFormulaEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetStatusFormulaEntity::getModelId, modelId)
                .eq(TargetStatusFormulaEntity::getTargetDeviceStatus, statusCode);
        return targetStatusFormulaMapper.selectList(wrapper);
    }

    /**
     * 设置传入的值是否在该范围内
     */
    @Override
    public void setFlagInFormulaEntity(TargetStatusFormulaEntity targetStatusFormulaEntity, String dataValStr) {
        //比较符号
        String operator = targetStatusFormulaEntity.getOperator();
        String targetValueOneStr = targetStatusFormulaEntity.getTargetValueOne();
        String targetValueTwoStr = targetStatusFormulaEntity.getTargetValueTwo();
        LambdaQueryWrapper<TargetModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetModelEntity::getTargetName, targetStatusFormulaEntity.getTargetName())
                .eq(TargetModelEntity::getModelId, targetStatusFormulaEntity.getModelId());
        TargetModelEntity targetModelEntity = targetModelMapper.selectOne(wrapper);
        // 字符比较
        if (TargetDataTypeEnum.STRING_TYPE.getCode().equals(targetModelEntity.getDataType())) {
            if (TargetOperatorEnum.EQUAL.getCode().equals(operator)) {
                targetStatusFormulaEntity.setFlag(Objects.equals(dataValStr, targetValueOneStr));
            } else {
                targetStatusFormulaEntity.setFlag(false);
            }
            return;
        }
        //输入值1
        double targetValueOne = Double.parseDouble(targetValueOneStr);
        //输入值2
        double targetValueTwo = 0.0;
        if (StringUtils.isNotBlank(targetValueTwoStr)) {
            targetValueTwo = Double.parseDouble(targetValueTwoStr);
        }
        double dataVal = Double.parseDouble(dataValStr);
        if (TargetOperatorEnum.EQUAL.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal == targetValueOne);
        } else if (TargetOperatorEnum.BIG.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal > targetValueOne);
        } else if (TargetOperatorEnum.SMALL.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal < targetValueOne);
        } else if (TargetOperatorEnum.BIG_EQU.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal >= targetValueOne);
        } else if (TargetOperatorEnum.SMALL_EQUAL.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal <= targetValueOne);
        } else if (TargetOperatorEnum.BETWEEN.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal >= targetValueOne && dataVal <= targetValueTwo);
        } else if (TargetOperatorEnum.BETWEEN_EX.getCode().equals(operator)) {
            targetStatusFormulaEntity.setFlag(dataVal > targetValueOne && dataVal < targetValueTwo);
        } else {
            targetStatusFormulaEntity.setFlag(false);
        }
    }

    @Override
    public List<CompatorStateEnumDTO> getFormulaComportorList() {
        return Stream.of(TargetOperatorEnum.values())
                .map(targetOperatorEnum -> CompatorStateEnumDTO.builder().code(targetOperatorEnum.getCode()).name(targetOperatorEnum.getName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<CompatorStateEnumDTO> getTargetSymbolList() {
        return Stream.of(TargetSymbolEnum.values())
                .map(targetSymbolEnum -> CompatorStateEnumDTO.builder().code(targetSymbolEnum.getCode()).name(targetSymbolEnum.getName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<TargetStatusFormulaEntity> getTargetStatusFormulaList(Integer targetModelId) {
        LambdaQueryWrapper<TargetStatusFormulaEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetStatusFormulaEntity::getModelId, targetModelId);
        return this.list(wrapper);
    }

    @Override
    public List<TargetStatusFormulaEntity> getStatusFormulaEntityList(List<TargetStatusFormulaEntity> targetStatusFormulaEntityList, int code) {
        return targetStatusFormulaEntityList.stream().
                filter(targetStatusFormulaEntity -> targetStatusFormulaEntity.getTargetDeviceStatus().equals(code))
                .collect(Collectors.toList());
    }


    @Override
    public String updateEntityById(List<TargetStatusFormulaEntity> targetStatusFormulaEntityList) {
        return targetStatusFormulaService.saveTargetStatusFormulaEntity(targetStatusFormulaEntityList);
    }

    @Override
    public List<TargetStatusFormulaEntity> getEntityById(Integer modelId, Integer targetDeviceStatus) {
        LambdaQueryWrapper<TargetStatusFormulaEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetStatusFormulaEntity::getTargetDeviceStatus, targetDeviceStatus)
                .eq(TargetStatusFormulaEntity::getModelId, modelId);
        return targetStatusFormulaMapper.selectList(wrapper);
    }
}
