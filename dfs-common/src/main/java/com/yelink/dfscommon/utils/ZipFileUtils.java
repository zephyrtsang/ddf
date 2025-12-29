package com.yelink.dfscommon.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @description: 压缩文件操作工具类
 * @author: shuang
 * @time: 2023/3/28
 */
@Slf4j
public class ZipFileUtils {



    /**
     * 压缩文件或文件夹
     * @param sourceFilePath
     * @param destFilePath
     * @throws Exception
     */
    public static void zip(String sourceFilePath, String destFilePath) throws Exception {
        FileOutputStream fos = new FileOutputStream(destFilePath);
        ZipOutputStream zos = new ZipOutputStream(fos);

        File file = new File(sourceFilePath);
        String basePath = file.getName();
        if (file.isDirectory()) {
            compressDirectory(file, basePath, zos);
        } else if (file.isFile()) {
            compressFile(file, basePath, zos);
        }

        zos.close();
        fos.close();
    }

    // 压缩文件夹
    private static void compressDirectory(File directory, String basePath, ZipOutputStream zos) throws Exception {
        File[] files = directory.listFiles();
        for (File file : files) {
            if (file.isDirectory()) {
                compressDirectory(file, basePath + "/" + file.getName(), zos);
            } else if (file.isFile()) {
                compressFile(file, basePath, zos);
            }
        }
    }

    // 压缩文件
    private static void compressFile(File file, String basePath, ZipOutputStream zos) throws Exception {
        String path = basePath + "/" + file.getName();
        ZipEntry entry = new ZipEntry(path);
        zos.putNextEntry(entry);
        FileInputStream fis = new FileInputStream(file);

        byte[] buffer = new byte[1024];
        int len;
        while ((len = fis.read(buffer)) > 0) {
            zos.write(buffer, 0, len);
        }

        fis.close();
        zos.closeEntry();
    }
}
