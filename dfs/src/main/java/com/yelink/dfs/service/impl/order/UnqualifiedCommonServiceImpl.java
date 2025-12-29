package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedMapper;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.order.UnqualifiedCommonService;
import com.yelink.dfs.service.user.SysUserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@Service
@AllArgsConstructor
public class UnqualifiedCommonServiceImpl implements UnqualifiedCommonService {
    private BaseTypeService baseTypeService;
    private SysUserService userService;
    private RecordWorkOrderUnqualifiedMapper recordWorkOrderUnqualifiedMapper;
    /**
     * 流水码获取质检信息
     *
     * @param productFlowCode
     * @return
     */
    @Override
    public List<RecordWorkOrderUnqualifiedEntity> getListByBarCode(String productFlowCode) {
        LambdaQueryWrapper<RecordWorkOrderUnqualifiedEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(RecordWorkOrderUnqualifiedEntity::getSequenceId, productFlowCode);
        List<RecordWorkOrderUnqualifiedEntity> unqualifieds = recordWorkOrderUnqualifiedMapper.selectList(lambdaQueryWrapper);
        //获取用户名,不良类型等
        for (RecordWorkOrderUnqualifiedEntity entity : unqualifieds) {
            entity.setDefectTypeName(baseTypeService.getDefectTypeNameByCode(entity.getDefectType()));
            String nickname = userService.getNicknameByUsername(entity.getCreateBy());
            entity.setCreateByName(nickname);
        }
        return unqualifieds;
    }


}
