package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;

import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-11 10:43
 */
public interface CodeTargetRecordService extends IService<CodeTargetRecordEntity> {

    /**
     * 记录标识属性
     * @param code
     * @param targetCode
     * @param targetValue
     * @param materialType
     */
   void addCodeTarget(String code,String targetCode,String targetValue,Integer materialType,String materialCode,String materialName,String reportBy,String result,String url);

    /**
     * 往mongoDB插入或修改数据
     * @param code
     * @param targetMap
     * @param materialType
     */
     void addCodeTargetMongodb(String code, Map<String, String> targetMap, Integer materialType);
}
