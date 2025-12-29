package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.pack.PackageTempRelateCodeEntity;

import java.util.List;

/**
 * 临时保存可以被包装码(DfsPackageTempRelateCode)表服务接口
 *
 * @author makejava
 * @since 2024-03-29 11:10:02
 */
public interface PackageTempRelateCodeService extends IService<PackageTempRelateCodeEntity> {

    /**
     * 添加可以被包装的流水码
     *
     * @param list
     */
    void inspectionPackageAddCanPackage(List<PackageTempRelateCodeEntity> list);
}

