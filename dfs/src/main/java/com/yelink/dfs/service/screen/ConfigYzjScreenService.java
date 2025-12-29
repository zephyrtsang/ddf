package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.screen.ConfigYzjScreenEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-03 11:57
 */
public interface ConfigYzjScreenService extends IService<ConfigYzjScreenEntity> {

    /**
     * 大屏Excel配置表导入(导入excel)
     *
     * @param
     * @return
     */
    void importFile(MultipartFile file) throws IOException;
}
