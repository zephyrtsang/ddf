package com.yelink.dfs.service.impl.code;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.SpecialTargetEnum;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.entity.code.dto.CodeTargetSubmitDTO;
import com.yelink.dfs.mapper.code.CodeTargetRecordMapper;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.product.MaterialProcessAssemblyService;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.entity.dfs.MaterialProcessAssemblyEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-11 10:43
 */
@Service
@AllArgsConstructor
public class CodeTargetRecordServiceImpl extends ServiceImpl<CodeTargetRecordMapper, CodeTargetRecordEntity> implements CodeTargetRecordService {

    private MongodbService mongodbService;
    private InfoNoticeConfigService infoNoticeConfigService;
    private MaterialProcessAssemblyService materialProcessAssemblyService;
    /**
     * 记录标识属性
     * @param code
     * @param targetCode
     * @param targetValue
     * @param materialType
     */
    @Override
    public void addCodeTarget(String code,String targetCode,String targetValue,Integer materialType,String materialCode,String materialName,String reportBy,String result,String url){
        if(StringUtils.isBlank(targetCode)){
            return;
        }
        Map<String,String> map = new HashMap<>(4);
        map.put(targetCode,targetValue);
        map.put(targetCode+Constant.TARGET_TIME, DateUtil.format(new Date(),DateUtil.DATETIME_FORMAT));
        map.put(targetCode+Constant.TARGET_BY,reportBy);
        map.put(targetCode+Constant.TARGET_RESULT,result);
        map.put(targetCode+Constant.TARGET_URL,result);
        //特殊消息处理
        specialTargetDeal(code,targetCode,targetValue,materialCode,materialName);
        addCodeTargetMongodb(code, map, materialType);

    }


    /**
     * 往mongoDB插入或修改数据
     * @param code
     * @param targetMap
     * @param materialType
     */
    @Override
    public void addCodeTargetMongodb(String code, Map<String, String> targetMap, Integer materialType) {
        CodeTargetSubmitDTO codeTargetSubmitDTO = CodeTargetSubmitDTO.builder()
                .code(code)
                .target(targetMap)
                .build();
        ConditionDTO conditionDTO = ConditionDTO.builder()
                .field("code").operator(OperatorEnum.is.name()).value(code).build();
        List<ConditionDTO> list = new ArrayList<>();
        list.add(conditionDTO);
        mongodbService.updateSectionalByConditions(codeTargetSubmitDTO, Constant.MATERIAL_TYPE_TARGET + materialType, list);
    }

    /**
     * 特殊指标处理
     * @param code
     * @param targetCode
     * @param targetValue
     * @param materialCode
     * @param materialName
     */
    private void specialTargetDeal(String code, String targetCode, String targetValue, String materialCode, String materialName) {
        try {
            if (StringUtils.isBlank(code) || StringUtils.isBlank(targetValue) || StringUtils.isBlank(materialCode)) {
                return;
            }
            //如果是工装使用寿命，发消息通知
            if (SpecialTargetEnum.ACTUAL_LIFESPAN.getCode().equals(targetCode)) {
                MaterialProcessAssemblyEntity materialProcessAssemblyEntity = materialProcessAssemblyService.lambdaQuery()
                        .eq(MaterialProcessAssemblyEntity::getMaterialCode, materialCode).last("limit 1").one();
                if (materialProcessAssemblyEntity != null && materialProcessAssemblyEntity.getLifeNoticeUp() != null && Double.valueOf(targetValue) >= materialProcessAssemblyEntity.getLifeNoticeUp()) {
                    //使用寿命超过理论寿命上限，发消息
                    infoNoticeConfigService.sendLocationMachineNotice(
                            NoticeConfigBuilder.builder()
                                    .noticeType(NoticeTypeEnum.PROCESS_ASSEMBLY_EXPIRATION_NOTICE.getCode())
                                    .theoryLife(materialProcessAssemblyEntity.getTheoryLife())
                                    .actualLifespan(targetValue)
                                    .lifeUnit(materialProcessAssemblyEntity.getLifeUnit())
                                    .lifeNoticeUp(materialProcessAssemblyEntity.getLifeNoticeUp())
                                    .materialCode(materialCode)
                                    .materialName(materialName)
                                    .build());
                }
            }
        }catch (Exception e){
            log.error("特殊条码指标处理失败",e);
        }
    }
}
