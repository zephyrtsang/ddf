package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.ProcessAssemblyEntity;
import com.yelink.dfscommon.common.service.ImportDataService;
import com.yelink.dfscommon.entity.common.FileModel;

import java.io.IOException;
import java.util.List;

/**
 * @author shenzm
 * @description 工艺工装管理
 * @Date 2022/9/16
 */
public interface ProcessAssemblyService extends IService<ProcessAssemblyEntity>, ImportDataService {


    void saveProcessAssembly(ProcessAssemblyEntity processAssemblyEntity);

    Page<ProcessAssemblyEntity> listPage(Integer current, Integer size,String code,String name);

    ProcessAssemblyEntity detail(Integer id);

    void update(ProcessAssemblyEntity processAssemblyEntity);

    void importAppendixData(List<FileModel> unzip, FileModel excelFile, String username) throws IOException;

}
