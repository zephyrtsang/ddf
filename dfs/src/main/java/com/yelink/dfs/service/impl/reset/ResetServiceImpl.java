package com.yelink.dfs.service.impl.reset;

import com.yelink.dfs.mapper.reset.ResetMapper;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.reset.ResetService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * @author ：wuzhipan
 * @date ：Created in 2023/10/11 13:52
 * @description：project define
 * @modified By：
 * @version: 1.0$
 */
@Service
@Slf4j
@AllArgsConstructor
public class ResetServiceImpl implements ResetService {
    private ResetMapper resetMapper;

    /**
     * 重置dfs相关数据异步方法
     * @param isBackUserConfig 是否备份用户数据
     * @param isBackDevelopmentConfig 是否备份开发数据
     */
    @Async
    @Override
    public void resetDfsAsync(Boolean isBackUserConfig,Boolean isBackDevelopmentConfig) {
        //备份数据
        if(isBackUserConfig){
            resetMapper.backUserConfig();
        }
        if(isBackDevelopmentConfig){
            resetMapper.backDevelopmentConfig();
        }
        //重置dfs数据库
        resetMapper.resetDfs();
        // 执行重启启动脚本
        File tempScript;
        try {
            tempScript = File.createTempFile("dfs_reset", ".sh");
            tempScript.deleteOnExit(); // 在 JVM 退出时删除临时文件

            // 从类路径加载脚本内容
            InputStream inputStream = getClass().getResourceAsStream("/reset/dfs_reset.sh");
            Files.copy(inputStream, tempScript.toPath(), StandardCopyOption.REPLACE_EXISTING);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", tempScript.getAbsolutePath());

            // 读取输出流
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                log.info("重置dfs的OUTPUT: " + line);
            }

            while ((line = errorReader.readLine()) != null) {
                log.error("重置dfs的ERROR: " + line);
            }
            int exitCode = process.waitFor();
            System.out.println("Exited with code: " + exitCode);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }


    /**
     * 重置其他服务相关数据异步方法
     * @param isBackUserConfig 是否备份用户数据
     * @param isBackDevelopmentConfig 是否备份开发数据
     */
    @Async
    @Override
    public void resetOthersAsync(Boolean isBackUserConfig,Boolean isBackDevelopmentConfig) {
        //恢复备份数据
        if(isBackUserConfig){
            resetMapper.resetUserConfig();
        }
        if(isBackDevelopmentConfig){
            resetMapper.resetDevelopmentConfig();
        }
        //重置dfs数据库
        resetMapper.resetOthers();
        // 执行重启启动脚本
        File tempScript;
        try {
            tempScript = File.createTempFile("other_reset", ".sh");
            tempScript.deleteOnExit(); // 在 JVM 退出时删除临时文件

            // 从类路径加载脚本内容
            InputStream inputStream = getClass().getResourceAsStream("/reset/other_reset.sh");
            Files.copy(inputStream, tempScript.toPath(), StandardCopyOption.REPLACE_EXISTING);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("bash", tempScript.getAbsolutePath());

            // 读取输出流
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                log.info("重置其余服务的OUTPUT: " + line);
            }

            while ((line = errorReader.readLine()) != null) {
                log.error("重置其余服务的ERROR: " + line);
            }
            int exitCode = process.waitFor();
            System.out.println("Exited with code: " + exitCode);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

    }
}
