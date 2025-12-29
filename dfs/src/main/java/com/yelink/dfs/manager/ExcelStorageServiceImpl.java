package com.yelink.dfs.manager;

import com.asyncexcel.core.service.IStorageService;
import com.yelink.dfs.provider.FdfsClientWrapper;
import com.yelink.dfscommon.utils.ExcelManageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Consumer;

/**
 * @description: 自定义 excel 导入导出文件存储
 * @author: shuang
 * @time: 2023/7/4
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelStorageServiceImpl implements IStorageService {

    private final FdfsClientWrapper fdfsClientWrapper;



    @Override
    public String write(String name, Consumer<OutputStream> osConsumer) throws Exception {
        return null;
    }

    @Override
    public String write(String name, InputStream data) throws Exception {
        ByteArrayInputStream byteArrayInputStream = null;
        String fileExtName = name.substring(name.indexOf(".") + 1);
        if ("xlsx".equals(fileExtName)) {
            //执行公式
            byteArrayInputStream = ExcelManageUtils.executeExcelFormula(data);
        }
        return fdfsClientWrapper.uploadFile(byteArrayInputStream == null ? data : byteArrayInputStream, fileExtName);
    }

    @Override
    public InputStream read(String path) throws Exception {
        return null;
    }

    @Override
    public boolean delete(String path) throws Exception {
        return false;
    }
}
