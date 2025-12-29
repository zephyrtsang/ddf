package com.yelink.dfscommon.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.FileInputStream;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/8/18
 */
@Slf4j
public class MyClassLoader extends ClassLoader {

    private String classPath;

    public MyClassLoader(String classPath) {
        this.classPath = classPath;
    }

    private byte[] loadByte(String name) throws Exception {
        name = name.replaceAll("\\.", "/");
        FileInputStream fis = new FileInputStream(classPath + "/" + name
                + ".class");
        int len = fis.available();
        byte[] data = new byte[len];
        fis.read(data);
        fis.close();
        return data;
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            byte[] data = loadByte(name);
            return defineClass(name, data, 0, data.length);
        } catch (Exception e) {
            log.error("", e);
            throw new ClassNotFoundException();
        }
    }
}
