package com.yelink.dfs.inner;

import com.yelink.dfs.entity.pack.PackageLevelEntity;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;
import com.yelink.dfs.service.pack.PackageLevelService;
import com.yelink.dfs.service.pack.PackageSchemeService;
import com.yelink.dfscommon.api.dfs.PackageSchemeInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 包装方案
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerPackageSchemeController implements PackageSchemeInterface {

    private PackageSchemeService packageSchemeService;
    private PackageLevelService packageLevelService;

    @Override
    public ResponseData listPackageLevelByPackageLevelId(Integer packageLevelId) {
        List<PackageLevelEntity> packageLevels = packageLevelService.listPackageLevelByPackageLevelId(packageLevelId);
        return ResponseData.success(packageLevels);
    }

    @Override
    public ResponseData getByCode(String code) {
        PackageSchemeEntity packageSchemeEntity = packageSchemeService.getDetailByCode(code);
        return ResponseData.success(packageSchemeEntity);
    }

    @Override
    public ResponseData getPackageLevelById(Integer id) {
        PackageLevelEntity entity = packageLevelService.getById(id);
        return ResponseData.success(entity);
    }
}
