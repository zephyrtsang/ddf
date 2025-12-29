package com.yelink.dfs.service.impl.pack;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.pack.PackageBoxEntity;
import com.yelink.dfs.entity.pack.PackageBoxMacSnRelationEntity;
import com.yelink.dfs.entity.pack.PackageTempRelateCodeEntity;
import com.yelink.dfs.mapper.pack.PackageTempRelateCodeMapper;
import com.yelink.dfs.service.pack.PackageBoxMacSnRelationService;
import com.yelink.dfs.service.pack.PackageBoxService;
import com.yelink.dfs.service.pack.PackageTempRelateCodeService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 临时保存可以被包装码(DfsPackageTempRelateCode)表服务实现类
 *
 * @author makejava
 * @since 2024-03-29 11:10:02
 */
@Service
public class PackageTempRelateCodeServiceImpl extends ServiceImpl<PackageTempRelateCodeMapper, PackageTempRelateCodeEntity> implements PackageTempRelateCodeService {
    @Resource
    private UserAuthenService userAuthenService;
    @Lazy
    @Resource
    private PackageBoxService packageBoxService;
    @Resource
    private PackageBoxMacSnRelationService packageBoxMacSnRelationService;

    @Override
    public void inspectionPackageAddCanPackage(List<PackageTempRelateCodeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 判断这个码,有没有被包装过
        String workOrderNumber = list.get(0).getWorkOrderNumber();
        List<Integer> boxIds = packageBoxService.lambdaQuery()
                .select(PackageBoxEntity::getId)
                .eq(PackageBoxEntity::getWorkOrderNumber, workOrderNumber)
                .list().stream().map(PackageBoxEntity::getId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(boxIds)) {
            List<String> flowCodes = list.stream().map(PackageTempRelateCodeEntity::getFlowCode).collect(Collectors.toList());
            List<PackageBoxMacSnRelationEntity> existRelates = packageBoxMacSnRelationService.lambdaQuery()
                    .in(PackageBoxMacSnRelationEntity::getBoxId, boxIds)
                    .in(PackageBoxMacSnRelationEntity::getNameplateSn, flowCodes)
                    .list();
            if (existRelates.size() > 0) {
                String codes = existRelates.stream().map(PackageBoxMacSnRelationEntity::getNameplateSn).collect(Collectors.joining(Constants.SEP));
                throw new ResponseException(codes + "已经被包装");
            }
        }
        String username = userAuthenService.getUsername();

        Date nowDate = new Date();
        List<PackageTempRelateCodeEntity> saves = new ArrayList<>();
        for (PackageTempRelateCodeEntity temp : list) {
            saves.add(PackageTempRelateCodeEntity.builder()
                    .workOrderNumber(temp.getWorkOrderNumber())
                    .flowCode(temp.getFlowCode())
                    .craftProcedureId(temp.getCraftProcedureId())
                    .createBy(username)
                    .createTime(nowDate)
                    .build());
        }
        this.saveBatch(saves);
    }
}

