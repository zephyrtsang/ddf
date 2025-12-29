package com.yelink.inner.config;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @description: profile文件加载
 * @author: shuang
 * @time: 2020/8/7
 */
@Slf4j
@Configuration
public class ProfileLeading {

    private List<JSONObject> list = new ArrayList<>();

    public List<JSONObject> getProfileObjByProductId(String productId) {
        Object object = null;
        for (JSONObject temp : list) {
            object = temp.get(productId);
            if (object != null) {
                break;
            }
        }
        return (List<JSONObject>) object;
    }

    @PostConstruct
    public void init() {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            Resource[] resources = resolver.getResources("classpath:profile/*.json");
            for (Resource resource : resources) {
                byte[] bytes = FileCopyUtils.copyToByteArray(resource.getInputStream());
                JSONObject jsonObject = JSON.parseObject(new String(bytes));
                list.add(jsonObject);
            }
        } catch (IOException e) {
            log.error("初始化profile文件错误", e);
        }
    }

}
