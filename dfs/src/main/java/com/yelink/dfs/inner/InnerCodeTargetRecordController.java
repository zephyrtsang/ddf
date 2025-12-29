package com.yelink.dfs.inner;

import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfscommon.api.dfs.CodeTargetRecordInterface;
import com.yelink.dfscommon.dto.dfs.TargetRecordDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @description: 指标记录
 * @author: shuang
 * @time: 2023/3/15
 */
@Slf4j
@RequiredArgsConstructor
@RestController
public class InnerCodeTargetRecordController implements CodeTargetRecordInterface {


    private final CodeTargetRecordService codeTargetRecordService;

    @Override
    public ResponseData targetRecordsAdd(List<CodeTargetRecordEntity> codeTargetRecordEntityList) {
        Date date=new Date();
        for(CodeTargetRecordEntity codeTargetRecordEntity:codeTargetRecordEntityList){
            codeTargetRecordEntity.setReportTime(date);
        }
        codeTargetRecordService.saveBatch(codeTargetRecordEntityList);
        return ResponseData.success();
    }

    @Override
    public ResponseData getTargetData(TargetRecordDTO targetRecordDTO) {
        List<CodeTargetRecordEntity> codeTargetRecordEntities = codeTargetRecordService.lambdaQuery()
                .in(CollectionUtils.isNotEmpty(targetRecordDTO.getCodes()), CodeTargetRecordEntity::getCode, targetRecordDTO.getCodes())
                .in(CollectionUtils.isNotEmpty(targetRecordDTO.getTargetNames()), CodeTargetRecordEntity::getTargetEname, targetRecordDTO.getTargetNames())
                .orderByDesc(CodeTargetRecordEntity::getId)
                .list();
        return ResponseData.success(codeTargetRecordEntities);
    }
}
