package com.yelink.dfs.service.aql;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.aql.AqlStandardEntity;
import com.yelink.dfs.entity.aql.dto.AqlAcReDTO;

/**
 * @author yangyang
 * @Date 2021/11/4 10:15
 */
public interface AqlService extends IService<AqlStandardEntity> {

    /**
     * 获取AQL对应的Ac、Re值
     *
     * @param scopeNum        批次数量
     * @param unqualified     产品检测不良数 (如果不填 只返回ac、re值)
     * @param inspectionLevel 检查水平枚举（s1、s2、s3、s4、g1、g2、g3）defaultValue = "g2"
     * @param aqlValue        AQL参考值枚举（0.01~1000）defaultValue = "1.0"
     * @param type            方案标准类型 0-正常 1-加严 2-放宽 defaultValue = "0"
     * @param batch           采样批次 1-一次 2-二次 3-多次 defaultValue = "1"
     * @return
     */
    AqlAcReDTO judgePass(Integer scopeNum, Integer unqualified, String inspectionLevel, Double aqlValue, Integer type, Integer batch);
}
