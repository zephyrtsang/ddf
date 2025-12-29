package com.yelink.inner.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.FileUtil;
import com.yelink.inner.entity.IotResponseData;
import com.yelink.inner.entity.IotTask;
import com.yelink.inner.entity.IotToken;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhuang
 * @description 向新版物联平台下发命令创建任务
 * @Date 2021/6/17
 */
@Service
@AllArgsConstructor
@Slf4j
public class IotService {

    private RestTemplate restTemplate;
    private WorkPropertise workPropertise;

    /**
     * 获取token
     */
    public String getToken() {
       return getTokenByServiceUrl(workPropertise.getServiceUrl());
    }

    public String getTokenByServiceUrl(String serviceUrl) {
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        httpHeaders.add("Authorization", "Basic aGF5bGlvbjoxMjM0NTY=");
        MultiValueMap<String, String> requestEntity = new LinkedMultiValueMap<>();
        requestEntity.add("grant_type", workPropertise.getGrantType());
        requestEntity.add("password", workPropertise.getPassword());
        requestEntity.add("username", workPropertise.getUsername());
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestEntity, httpHeaders);
        ResponseEntity<IotToken> responseEntity = restTemplate.postForEntity(
                serviceUrl + "/auth/oauth/token", request, IotToken.class
        );
        if(responseEntity.getStatusCode().equals(HttpStatus.OK)){
            IotToken token = responseEntity.getBody();
            assert token != null;
            return token.getToken_type() + " " + token.getAccess_token();
        }
        return null;
    }

    /**
     * 创建Kafka任务
     *
     * @param
     * @return jobId 任务ID
     */
    public Integer addTask(Integer collectionInterval, String deviceName, String productKey, String path, String token, String workOrderName, String databasePrefix) throws IOException {
        String jsonFile = FileUtil.readJsonFile(path);
        if (StringUtils.isEmpty(jsonFile)) {
            log.info("找不到{}的配置文件", deviceName);
            return null;
        }
        String newJsonFile = jsonFile.replace("${workOrderName}", workOrderName).replace("${materialCode}", databasePrefix);
        log.info("请求iot平台模板json：{}", newJsonFile);
        InputStream inputStream = new ByteArrayInputStream(newJsonFile.getBytes());
        // 转成MultipartFile
        File file = new File(path);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), "text/plain", inputStream);
        ByteArrayResource fileAsResource = new ByteArrayResource(multipartFile.getBytes()) {
            @Override
            public String getFilename() {
                return multipartFile.getOriginalFilename();
            }

            @Override
            public long contentLength() {
                return multipartFile.getSize();
            }
        };
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        // 设置token
        httpHeaders.add("Authorization", token);
        httpHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> requestEntity = new LinkedMultiValueMap<>();
        requestEntity.add("collectionInterval", collectionInterval);
        requestEntity.add("deviceName", deviceName);
        requestEntity.add("productKey", productKey);
        requestEntity.add("file", fileAsResource);
        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(requestEntity, httpHeaders);
        ResponseEntity<ResponseData> responseEntity = restTemplate.exchange(workPropertise.getServiceUrl() + "/device/datax/task", HttpMethod.POST, request, ResponseData.class);
        ResponseData responseData = responseEntity.getBody();
        log.info("请求iot创建任务返回：{}", responseData);
        assert responseData != null;
        if (responseData.getCode().equals(ResponseData.IOT_SUCCESS_CODE)) {
            JSONObject object = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData()));
            return object.getInteger("jobId");
        }
        //服务异常或数据查询不到直接返回空的数据即可
        return null;
    }

    /**
     * 获取Kafka所有任务
     *
     * @param
     * @return
     */
    public List<IotTask> getAllTask(String token, String productKey) {
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        // 设置token
        httpHeaders.add("Authorization", token);
        httpHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> requestEntity = new LinkedMultiValueMap<>();
        HttpEntity<MultiValueMap> request = new HttpEntity<>(requestEntity, httpHeaders);
        ResponseEntity<ResponseData> responseEntity = restTemplate.exchange(workPropertise.getServiceUrl()
                        + "/device/datax/task?productKey=" + productKey
                , HttpMethod.GET, request, ResponseData.class);
        ResponseData responseData = responseEntity.getBody();
        assert responseData != null;
        if (responseData.getCode().equals(ResponseData.IOT_SUCCESS_CODE)) {
            Object items = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).get("items");
            return JSONObject.parseArray(JSONObject.toJSONString(items), IotTask.class);
        }
        //服务异常或数据查询不到直接返回空的数据即可
        return new ArrayList<>();
    }

    /**
     * 开启Kafka任务
     *
     * @param
     * @return
     */
    public Map<String, Object> openTask(String jobIds, String token) {
        List<String> list = Arrays.asList(jobIds.split(","));
        Map<String, List<String>> map = new HashMap<>();
        map.put("jobIds", list);
        String jsonString = JSON.toJSONString(map);

        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        // 设置token
        httpHeaders.add("Authorization", token);
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(jsonString, httpHeaders);
        ResponseEntity<ResponseData> responseEntity = restTemplate.exchange(workPropertise.getServiceUrl() + "/device/datax/task/start", HttpMethod.POST, request, ResponseData.class);
        ResponseData responseData = responseEntity.getBody();
        assert responseData != null;
        if (responseData.getCode().equals(ResponseData.IOT_SUCCESS_CODE)) {
            return JSONObject.parseObject(JSONObject.toJSONString(responseData.getData()));
        }
        //服务异常或数据查询不到直接返回空的数据即可
        return new HashMap<>(0);
    }


    /**
     * 删除Kafka任务
     *
     * @param
     * @return
     */
    public void removeTask(String jobIds, String token) {
        if (StringUtils.isEmpty(jobIds)) {
            log.info("删除的任务id不能为空");
            return;
        }
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        // 设置token
        httpHeaders.add("Authorization", token);
        HttpEntity<MultiValueMap<String,Object>> request = new HttpEntity<>(null, httpHeaders);
        ResponseEntity<ResponseData> responseEntity = restTemplate.exchange(workPropertise.getServiceUrl() + "/device/datax/task/" + jobIds,
                HttpMethod.DELETE, request, ResponseData.class);
        ResponseData responseData = responseEntity.getBody();
        assert responseData != null;
        if (!ResponseData.IOT_SUCCESS_CODE.equals(responseData.getCode())) {
            log.error("删除Kafka任务失败");
            throw new ResponseException(responseData);
        }
        log.info("删除Kafka任务成功，jobIds：{}", jobIds);
    }

    /**
     * 查询Kafka当前任务
     *
     * @param
     * @return
     */
    public IotTask getTaskByJobId(Integer jobId, String token) {
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        // 设置token
        httpHeaders.add("Authorization", token);
        MultiValueMap<String, Object> requestEntity = new LinkedMultiValueMap<>();
        HttpEntity<MultiValueMap<String,Object>> request = new HttpEntity<>(requestEntity, httpHeaders);
        ResponseEntity<ResponseData> responseEntity = restTemplate.exchange(workPropertise.getServiceUrl() + "/device/datax/task?jobId=" + jobId,
                HttpMethod.GET, request, ResponseData.class);
        ResponseData responseData = responseEntity.getBody();
        assert responseData != null;
        if (ResponseData.IOT_SUCCESS_CODE.equals(responseData.getCode())) {
            Object items = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).get("items");
            List<IotTask> iotTasks = JSONObject.parseArray(JSONObject.toJSONString(items), IotTask.class);
            if (CollectionUtils.isEmpty(iotTasks)) {
                return null;
            }
            return iotTasks.get(0);
        }
        //服务异常或数据查询不到直接返回空的数据即可
        return null;
    }

    /**
     * 创建IOT平台的设备信息
     *
     * @param
     * @return
     */
    public void addIotDeviceData(String token, String productKey, String deviceName) {
        try {
            //创建请求对象
            HttpHeaders httpHeaders = new HttpHeaders();
            // 设置token
            httpHeaders.add("Authorization", token);
            httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, Object> requestEntity = new LinkedMultiValueMap<>();
            requestEntity.add("productKey", productKey);
            requestEntity.add("deviceName", deviceName);
            HttpEntity<MultiValueMap<String,Object>> request = new HttpEntity<>(requestEntity, httpHeaders);
            ResponseEntity<ResponseData> responseEntity = restTemplate.exchange(workPropertise.getServiceUrl() + "/device/device", HttpMethod.POST, request, ResponseData.class);
            ResponseData responseData = responseEntity.getBody();
            assert responseData != null;
            if (!ResponseData.IOT_SUCCESS_CODE.equals(responseData.getCode())) {
                log.error("iot平台创建设备失败，返回信息：{}", responseData);
            }
            log.info("iot平台创建设备成功，productKey：{}，deviceName：{}", productKey, deviceName);
        } catch (Exception e) {
            log.error("创建IOT平台的设备信息错误", e);
        }
    }

    /**
     * IOT平台通用请求
     *
     * @param suffixUrl     请求路径（包含非body请求参数）
     * @param method        请求方式
     * @param requestEntity body请求参数
     * @return
     */
    public ResponseData requestIotService(String suffixUrl, HttpMethod method, MultiValueMap<String, Object> requestEntity) {
        String token = null;
        try {
//            token = getToken();
            token = ExtApiUtil.getTokenBasedOnContext();
        } catch (Exception e) {
            log.error("获取iot的token失败", e);
        }
        if (StringUtils.isEmpty(token)) {
            return ResponseData.fail();
        }
        return this.requestIotService(token, suffixUrl, method, requestEntity);
    }

    /**
     * IOT平台通用请求（循环多次调用使用）
     *
     * @param token         token
     * @param suffixUrl     请求路径（包含非body请求参数）
     * @param method        请求方式
     * @param requestEntity body请求参数
     * @return
     */
    public ResponseData requestIotService(String token, String suffixUrl, HttpMethod method, MultiValueMap<String, Object> requestEntity) {
        try {
            String url = workPropertise.getServiceUrl() + suffixUrl;
            //创建请求对象
            HttpHeaders httpHeaders = new HttpHeaders();
            // 设置token
            httpHeaders.add("Authorization", token);
            httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            HttpEntity<MultiValueMap<String,Object>> request = new HttpEntity<>(requestEntity, httpHeaders);
            ResponseEntity<IotResponseData> responseEntity = restTemplate.exchange(url, method, request, IotResponseData.class);
            IotResponseData iotResponseData = responseEntity.getBody();
            assert iotResponseData != null;
            if (!ResponseData.IOT_SUCCESS_CODE.equals(iotResponseData.getCode())) {
                log.error("iot服务操作失败，请求路径：{}，请求参数：{}，返回信息：{}", url, JSON.toJSONString(requestEntity), iotResponseData);
                return iotResponseData.getResponseData();
            }
            log.info("iot服务操作成功，返回信息：{}", iotResponseData);
            return iotResponseData.getResponseData();
        } catch (Exception e) {
            log.error("iot服务调用错误", e);
        }
        return ResponseData.fail();
    }

}
