package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.defect.DefectRecordPicEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.mapper.defect.DefectRecordPicMapper;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.defect.DefectRecordPicService;
import jakarta.annotation.Resource;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-22 14:32
 */
@Service
public class DefectRecordPicServiceImpl extends ServiceImpl<DefectRecordPicMapper, DefectRecordPicEntity> implements DefectRecordPicService {

    @Resource
    private UploadService uploadService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(List<RecordWorkOrderUnqualifiedEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<DefectRecordPicEntity> picEntities = new ArrayList<>();
        for (RecordWorkOrderUnqualifiedEntity unqualifiedEntity : list) {
            if (CollectionUtils.isEmpty(unqualifiedEntity.getPicUrls())) {
                continue;
            }
            unqualifiedEntity.getPicUrls().forEach(picUrl ->
                    picEntities.add(
                            DefectRecordPicEntity.builder().serialNumber(unqualifiedEntity.getSerialNumber())
                                    .barCode(unqualifiedEntity.getSequenceId()).url(picUrl)
                                    .defectType(unqualifiedEntity.getDefectType())
                                    .defectName(unqualifiedEntity.getAbnormalName())
                                    .build()
                    ));
        }
        this.saveBatch(picEntities);
        for (DefectRecordPicEntity picEntity : picEntities) {
            //标记上传文件
            uploadService.markUploadFile(picEntity.getUrl(), picEntity);
        }
    }
}
