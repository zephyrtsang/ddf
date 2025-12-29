package com.yelink.inner.service.impl.command;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfscommon.dto.ElectronicRackDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.common.IotService;
import com.yelink.inner.constant.iot.CommandDTO;
import com.yelink.inner.data.access.SensorIotSetInfo;
import com.yelink.inner.entity.ElectronicRackCommandEntity;
import com.yelink.inner.manager.YelinkiotInterface;
import com.yelink.inner.service.CommandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.Resource;

/**
 * @Description: 电子料架点灯服务
 * @Author: shenzm
 * @Date: 2022/11/8
 */
@Slf4j
@Service(Constant.ELECTRONIC_RACK)
public class CommandElectronicRackImpl implements CommandService {


    @Resource
    private YelinkiotInterface yelinkiotInterface;
    @Resource
    private IotService iotService;
    @Resource
    private WorkPropertise workPropertise;
    @Resource
    private RestTemplate restTemplate;

    @Override
    public ResponseData sendCommand(SensorIotSetInfo sensorIotSetInfo) {
        //获取token
        String token = iotService.getTokenByServiceUrl(workPropertise.getCommandUrl());
        ElectronicRackDTO electronicRackDTO = JSONObject.parseObject(sensorIotSetInfo.getSetData(), ElectronicRackDTO.class);
        ElectronicRackCommandEntity electronicRackCommandEntity = ElectronicRackCommandEntity.builder()
                .devId("0")
                .color(electronicRackDTO.getColor())
                .storage(electronicRackDTO.getStorage())
                .cycle("200")
                .retain("0").build();
        CommandDTO commandDTO = CommandDTO.builder()
                .devName(electronicRackDTO.getDevId())
                .inputParams(JSONObject.toJSONString(electronicRackCommandEntity))
                .build();
        String commandParam = JacksonUtil.toJSONString(commandDTO);
        log.info("下发命令参数：" + commandParam);
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        httpHeaders.set("Authorization", token);
        HttpEntity<Object> httpEntity = new HttpEntity<>(commandDTO, httpHeaders);

        ResponseEntity<ResponseData> responseEntity = restTemplate.postForEntity(
                workPropertise.getCommandUrl() + "/device/device/command", httpEntity, ResponseData.class
        );
        log.info("设备下发命令接口返回：" + responseEntity);

        ResponseData command;
        if (responseEntity.getStatusCode().equals(HttpStatus.OK)) {
            command = responseEntity.getBody();
        } else {
            return ResponseData.fail();
        }

        //ResponseData command = yelinkiotInterface.command(token, commandDTO);
        if (ResponseData.IOT_SUCCESS_CODE.equals(command.getCode())) {
            log.info("点灯成功");
            return ResponseData.success();
        }
        log.error(command.getMessage());
        return ResponseData.fail();
    }
}
