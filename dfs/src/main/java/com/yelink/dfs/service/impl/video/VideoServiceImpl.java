package com.yelink.dfs.service.impl.video;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.config.VideoConfig;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.video.VideoEntity;
import com.yelink.dfs.entity.video.VideoPlayEntity;
import com.yelink.dfs.entity.video.dto.YelinkVideoDeviceDTO;
import com.yelink.dfs.entity.video.dto.YelinkVideoDeviceStreamInfoDTO;
import com.yelink.dfs.entity.video.vo.VideoDeviceTreeVO;
import com.yelink.dfs.manager.YelinkVideoInterface;
import com.yelink.dfs.mapper.video.VideoMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.video.VideoService;
import com.yelink.dfs.utils.SignatureUtils;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @description: 视频设备业务
 * @author: shuang
 * @time: 2022/1/18
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class VideoServiceImpl extends ServiceImpl<VideoMapper, VideoEntity> implements VideoService {
    private final AreaService areaService;
    private final GridService gridService;
    private final ProductionLineService productionLineService;
    private final FacilitiesService facilitiesService;
    private final YelinkVideoInterface yelinkVideoInterface;
    private final VideoConfig videoConfig;
    private final MessagePushToKafkaService messagePushToKafkaService;
    private final MessagePushToKafkaService kafkaService;
    private final SysUserService sysUserService;

    @Override
    public Page<VideoEntity> page(String deviceName, String deviceCode, Integer current, Integer size) {
        QueryWrapper<VideoEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<VideoEntity> lambdaQueryWrapper = queryWrapper.lambda();
        WrapperUtil.like(lambdaQueryWrapper, VideoEntity::getDeviceName, deviceName);
        WrapperUtil.like(lambdaQueryWrapper, VideoEntity::getDeviceCode, deviceCode);
        Page<VideoEntity> page = page(new Page<>(current, size), queryWrapper);
        showName(page.getRecords());
        return page;
    }

    private void showName(List<VideoEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Map<String, String> nickNames = sysUserService.getUserNameNickMap(null);
        for (VideoEntity entity : list) {
            entity.setCreateByName(nickNames.get(entity.getCreateBy()));
            entity.setUpdateByName(nickNames.get(entity.getUpdateBy()));
        }
    }


    @Override
    public VideoPlayEntity playback(String netIden, String startTime, String endTime, String deviceCode) {
        VideoEntity videoEntity = selectByDeviceCode(deviceCode);
        if (null == videoEntity) {
            throw new ResponseException(RespCodeEnum.VIDEO_NOT_EXITS);
        }
        try {
            //1.格式化告警时间
            Map<String, String> params = new HashMap<>(6);
            params.put("AccessKeyId", videoConfig.getAccessKey());
            params.put("deviceSn", deviceCode);
            params.put("startTime", startTime);
            params.put("endTime", endTime);
            //3.公共参数---当前时间
            Date date = new Date();
            String timestamp = DateUtil.format(date, DateUtil.DATETIME_FORMAT_T_Z);
            params.put("Timestamp", timestamp);
            //4.公共参数---随机数
            String signatureNonce = String.valueOf(date.getTime());
            params.put("SignatureNonce", signatureNonce);
            //5.公共参数---签名
            String signature = SignatureUtils.generate("POST", params, videoConfig.getAccessKeySecret());
            ResponseData responseData = yelinkVideoInterface.getVideoPlayback(videoConfig.getAccessKey(), signature, timestamp, signatureNonce, params, netIden);
            if (!responseData.getCode().equals(ResponseData.SUCCESS_CODE)) {
                log.error("获取回放地址信息结果:{}", responseData);
                throw new ResponseException("获取回放地址失败");
            }
            String flvAddr = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).getString("flv_addr");
            String hlsAddr = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).getString("hls_addr");
            String rtmpAddr = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).getString("rtmp_addr");
            return VideoPlayEntity.builder()
                    .deviceCode(deviceCode)
                    .deviceName(videoEntity.getDeviceName())
                    .flvAddr(flvAddr)
                    .hlsAddr(hlsAddr)
                    .rtmpAddr(rtmpAddr)
                    .build();
        } catch (Exception e) {
            log.error("获取回放地址信息失败", e);
            throw new ResponseException(videoEntity.getDeviceName() + "获取回放地址失败");
        }
    }


    @Override
    public VideoPlayEntity playLive(String netIden, String deviceCode) {
        VideoEntity videoEntity = selectByDeviceCode(deviceCode);
        if (null == videoEntity) {
            throw new ResponseException(RespCodeEnum.VIDEO_NOT_EXITS);
        }
        try {
            //1.格式化告警时间
            Map<String, String> params = new HashMap<>(4);
            params.put("AccessKeyId", videoConfig.getAccessKey());
            params.put("deviceSn", deviceCode);
            //3.公共参数---当前时间
            Date date = new Date();
            String timestamp = DateUtil.format(date, DateUtil.DATETIME_FORMAT_T_Z);

            params.put("Timestamp", timestamp);
            //4.公共参数---随机数
            String signatureNonce = String.valueOf(date.getTime());
            params.put("SignatureNonce", signatureNonce);
            //5.公共参数---签名
            String signature = SignatureUtils.generate("POST", params, videoConfig.getAccessKeySecret());
            log.info("请求参数：{},{},{},{},{},{}", signature, timestamp, signatureNonce, params, netIden, videoConfig.getAccessKey());
            ResponseData responseData = yelinkVideoInterface.getVideoPlayLive(videoConfig.getAccessKey(), signature, timestamp, signatureNonce, params, netIden);
            if (!responseData.getCode().equals(ResponseData.SUCCESS_CODE)) {
                log.error("获取直播地址信息结果:{}", responseData);
                throw new ResponseException("获取直播地址失败");
            }
            String flvAddr = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).getString("flv_addr");
            String hlsAddr = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).getString("hls_addr");
            String rtmpAddr = JSONObject.parseObject(JSONObject.toJSONString(responseData.getData())).getString("rtmp_addr");
            return VideoPlayEntity.builder()
                    .deviceCode(deviceCode)
                    .deviceName(videoEntity.getDeviceName())
                    .flvAddr(flvAddr)
                    .hlsAddr(hlsAddr)
                    .rtmpAddr(rtmpAddr)
                    .build();
        } catch (Exception e) {
            log.error("获取直播地址信息失败", e);
            throw new ResponseException(videoEntity.getDeviceName() + "获取直播地址失败");
        }
    }

    @Override
    public VideoEntity selectByDeviceCode(String deviceCode) {
        QueryWrapper<VideoEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(VideoEntity::getDeviceCode, deviceCode);
        VideoEntity entity = getOne(queryWrapper);
        showName(Stream.of(entity).collect(Collectors.toList()));
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public VideoEntity saveVideoEntity(VideoEntity videoEntity) {
        // 调用视频云平台接口, 如果存在则在本地添加，同时从云平台获取设备的信息初始化在线状态字段。如果不存在则在本地添加，初始化摄像头状态为离线
        YelinkVideoDeviceDTO videoDevice = getYelinkVideoDevice(videoEntity.getDeviceCode());
        boolean isOnline = Objects.nonNull(videoDevice) ? videoDevice.getOnline() : false;
        videoEntity.setOnline(isOnline);

        save(videoEntity);
        //推送消息
        kafkaService.pushNewMessage(videoEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.VIDEO_EQUIPMENT_ADD_MESSAGE);
        return videoEntity;
    }

    /**
     * 请求视频云获取视频设备信息
     */
    @Override
    public YelinkVideoDeviceDTO getYelinkVideoDevice(String deviceSn) {
        try {
            //1.请求体
            Map<String, String> params = new HashMap<>(8);
            params.put("deviceSn", deviceSn);
            params.put("AccessKeyId", videoConfig.getAccessKey());
            // 公共参数---当前时间
            Date date = new Date();
            String timestamp = DateUtil.format(date, DateUtil.DATETIME_FORMAT_T_Z);
            params.put("Timestamp", timestamp);
            // 公共参数---随机数
            String signatureNonce = String.valueOf(date.getTime());
            params.put("SignatureNonce", signatureNonce);
            // 公共参数---签名
            String signature = SignatureUtils.generate("POST", params, videoConfig.getAccessKeySecret());

            ResponseData responseData = yelinkVideoInterface.getVideoDevice(videoConfig.getAccessKey(), signature, timestamp, signatureNonce, params);
            log.info("请求获取视频设备信息接口,结果：{}", responseData);
            return JacksonUtil.getResponseObject(responseData, YelinkVideoDeviceDTO.class);
        } catch (Exception e) {
            log.error("获取视频设备信息失败,", e);
        }
        return null;
    }

    /**
     * 获取设备流信息
     */
    @Override
    public YelinkVideoDeviceStreamInfoDTO getYelinkVideoDeviceStreamInfo(String deviceSn) {
        try {
            //1.请求体
            Map<String, String> params = new HashMap<>(8);
            params.put("deviceSn", deviceSn);

            params.put("AccessKeyId", videoConfig.getAccessKey());
            // 公共参数---当前时间
            Date date = new Date();
            String timestamp = DateUtil.format(date, DateUtil.DATETIME_FORMAT_T_Z);
            params.put("Timestamp", timestamp);
            // 公共参数---随机数
            String signatureNonce = String.valueOf(date.getTime());
            params.put("SignatureNonce", signatureNonce);
            // 公共参数---签名
            String signature = SignatureUtils.generate("POST", params, videoConfig.getAccessKeySecret());

            ResponseData responseData = yelinkVideoInterface.getVideoDeviceStreamInfo(videoConfig.getAccessKey(), signature, timestamp, signatureNonce, params);
            log.info("请求获取视频设备流信息接口,结果：{}", responseData);
            return JacksonUtil.getResponseObject(responseData, YelinkVideoDeviceStreamInfoDTO.class);
        } catch (Exception e) {
            log.error("获取设备流信息失败,", e);
        }
        return null;
    }

    @Override
    public boolean control(String deviceCode, String posX, String posY, String zoom) {
        try {
            //1.请求体
            Map<String, String> params = new HashMap<>(8);
            params.put("deviceSn", deviceCode);
            params.put("posX", posX);
            params.put("posY", posY);
            params.put("zoom", zoom);

            params.put("AccessKeyId", videoConfig.getAccessKey());
            // 公共参数---当前时间
            Date date = new Date();
            String timestamp = DateUtil.format(date, DateUtil.DATETIME_FORMAT_T_Z);
            params.put("Timestamp", timestamp);
            // 公共参数---随机数
            String signatureNonce = String.valueOf(date.getTime());
            params.put("SignatureNonce", signatureNonce);
            // 公共参数---签名
            String signature = SignatureUtils.generate("POST", params, videoConfig.getAccessKeySecret());

            ResponseData responseData = yelinkVideoInterface.control(videoConfig.getAccessKey(), signature, timestamp, signatureNonce, params);
            if (!responseData.getCode().equals(ResponseData.SUCCESS_CODE)) {
                log.error("请求云台控制接口,结果：{}", responseData);
                throw new ResponseException("请求云台控制接口失败");
            }
            return true;
        } catch (Exception e) {
            log.error("请求云台控制接口失败,", e);
            throw new ResponseException("请求云台控制接口失败");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public VideoEntity updateVideoEntityById(VideoEntity videoEntity) {
        VideoEntity oldVideoEntity = this.getById(videoEntity.getId());
        updateById(videoEntity);

        if (oldVideoEntity != null && !oldVideoEntity.getDeviceName().equals(videoEntity.getDeviceName())) {
            // 修改了视频设备名称, 发送消息到scr模块
            messagePushToKafkaService.pushNewMessage(videoEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.VIDEO_UPDATE_NAME);
        }
        //推送消息
        kafkaService.pushNewMessage(videoEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.VIDEO_EQUIPMENT_UPDATE_MESSAGE);
        return videoEntity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeVideoEntityById(int id) {
        VideoEntity oldVideoEntity = this.getById(id);
        removeById(id);

        // 删除了视频设备名称, 发送消息到scr模块
        messagePushToKafkaService.pushNewMessage(oldVideoEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.VIDEO_DELETE);
        //推送消息
        kafkaService.pushNewMessage(oldVideoEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.VIDEO_EQUIPMENT_DELETE_MESSAGE);
    }

    @Override
    public List<VideoDeviceTreeVO> treeList() {
        List<VideoDeviceTreeVO> resp = new ArrayList<>();

        List<VideoEntity> allVideoDevices = this.list();
        // 没有选择工厂模型树的视频设备
        List<VideoEntity> notAreaDevices = allVideoDevices.stream().filter(res -> Objects.isNull(res.getAid())).collect(Collectors.toList());
        for (VideoEntity notAreaDevice : notAreaDevices) {
            resp.add(VideoDeviceTreeVO.builder()
                    .videoDevice(notAreaDevice)
                    .build());
        }

        // 选择了选择工厂模型树的视频设备, 按厂区分组
        Map<Integer, List<VideoEntity>> aidDevicesMap = allVideoDevices.stream()
                .filter(res -> Objects.nonNull(res.getAid()))
                .collect(Collectors.groupingBy(VideoEntity::getAid));
        // 查询厂区名称
        Map<Integer, String> aidNameMap = new HashMap<>(8), gidNameMap = new HashMap<>(8),
                lineIdNameMap = new HashMap<>(8), fidNameMap = new HashMap<>(8);
        if (!CollectionUtils.isEmpty(aidDevicesMap.keySet())) {
            aidNameMap = areaService.lambdaQuery()
                    .select(AreaEntity::getAid, AreaEntity::getAname)
                    .list()
                    .stream().collect(Collectors.toMap(AreaEntity::getAid, AreaEntity::getAname));
            Set<Integer> gridSet = allVideoDevices.stream().map(VideoEntity::getGid).filter(Objects::nonNull).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(gridSet)) {
                gidNameMap = gridService.lambdaQuery()
                        .select(GridEntity::getGid, GridEntity::getGname)
                        .in(GridEntity::getGid, gridSet)
                        .list()
                        .stream().collect(Collectors.toMap(GridEntity::getGid, GridEntity::getGname));
            }
            Set<Integer> lineIdSet = allVideoDevices.stream().map(VideoEntity::getLineId).filter(Objects::nonNull).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(lineIdSet)) {
                lineIdNameMap = productionLineService.lambdaQuery()
                        .select(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName)
                        .in(ProductionLineEntity::getProductionLineId, lineIdSet)
                        .list()
                        .stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
            }
            Set<Integer> fidSet = allVideoDevices.stream().map(VideoEntity::getFid).filter(Objects::nonNull).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(fidSet)) {
                fidNameMap = facilitiesService.lambdaQuery()
                        .select(FacilitiesEntity::getFid, FacilitiesEntity::getFname)
                        .eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode())
                        .in(FacilitiesEntity::getFid, fidSet)
                        .list()
                        .stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));
            }
        }
        for (Map.Entry<Integer, List<VideoEntity>> aidEntry : aidDevicesMap.entrySet()) {
            List<VideoDeviceTreeVO> aidSubs = new ArrayList<>();
            resp.add(VideoDeviceTreeVO.builder()
                    .id(aidEntry.getKey())
                    .name(aidNameMap.get(aidEntry.getKey()))
                    .idType(VideoDeviceTreeVO.AID)
                    .subs(aidSubs)
                    .build());
            // 只选择了厂区的视频设备
            List<VideoEntity> notGidDevices = aidEntry.getValue().stream().filter(res -> Objects.isNull(res.getGid())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(notGidDevices)) {
                List<VideoDeviceTreeVO> notGidSubs = notGidDevices.stream().map(res ->
                        VideoDeviceTreeVO.builder()
                                .videoDevice(res)
                                .build())
                        .collect(Collectors.toList());
                aidSubs.addAll(notGidSubs);
            }

            // 选择了厂区-车间的视频设备, 按车间分组
            Map<Integer, List<VideoEntity>> gidDevicesMap = aidEntry.getValue().stream()
                    .filter(res -> Objects.nonNull(res.getGid()))
                    .collect(Collectors.groupingBy(VideoEntity::getGid));
            for (Map.Entry<Integer, List<VideoEntity>> gidEntry : gidDevicesMap.entrySet()) {
                List<VideoDeviceTreeVO> gridSubs = new ArrayList<>();
                aidSubs.add(VideoDeviceTreeVO.builder()
                        .id(gidEntry.getKey())
                        .name(gidNameMap.get(gidEntry.getKey()))
                        .idType(VideoDeviceTreeVO.GID)
                        .subs(gridSubs)
                        .build());

                // 只选择了产区-车间的视频设备
                List<VideoEntity> notLineIdDevices = gidEntry.getValue().stream().filter(res -> Objects.isNull(res.getLineId())).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(notLineIdDevices)) {
                    List<VideoDeviceTreeVO> notLineIdSubs = notLineIdDevices.stream().map(res ->
                            VideoDeviceTreeVO.builder()
                                    .videoDevice(res)
                                    .build())
                            .collect(Collectors.toList());
                    gridSubs.addAll(notLineIdSubs);
                }

                // 选择了产区-车间-产线的视频设备,按产线分组
                Map<Integer, List<VideoEntity>> lineIdDevicesMap = gidEntry.getValue().stream()
                        .filter(res -> Objects.nonNull(res.getLineId()))
                        .collect(Collectors.groupingBy(VideoEntity::getLineId));
                for (Map.Entry<Integer, List<VideoEntity>> lineIdEntry : lineIdDevicesMap.entrySet()) {
                    List<VideoDeviceTreeVO> lineIdSubs = new ArrayList<>();
                    gridSubs.add(VideoDeviceTreeVO.builder()
                            .id(lineIdEntry.getKey())
                            .name(lineIdNameMap.get(lineIdEntry.getKey()))
                            .idType(VideoDeviceTreeVO.LINE_ID)
                            .subs(lineIdSubs)
                            .build());

                    // 只选择了产区-车间-产线的视频设备
                    List<VideoEntity> notFidDevices = lineIdEntry.getValue().stream().filter(res -> Objects.isNull(res.getFid())).collect(Collectors.toList());
                    if (!CollectionUtils.isEmpty(notFidDevices)) {
                        List<VideoDeviceTreeVO> notFidSubs = notFidDevices.stream().map(res ->
                                VideoDeviceTreeVO.builder()
                                        .videoDevice(res)
                                        .build())
                                .collect(Collectors.toList());
                        lineIdSubs.addAll(notFidSubs);
                    }

                    // 选择了产区-车间-产线-工位的视频设备,按工位分组
                    Map<Integer, List<VideoEntity>> fidDevicesMap = lineIdEntry.getValue().stream()
                            .filter(res -> Objects.nonNull(res.getFid()))
                            .collect(Collectors.groupingBy(VideoEntity::getFid));
                    for (Map.Entry<Integer, List<VideoEntity>> fidEntry : fidDevicesMap.entrySet()) {
                        List<VideoDeviceTreeVO> fidSubs = new ArrayList<>();
                        lineIdSubs.add(VideoDeviceTreeVO.builder()
                                .id(fidEntry.getKey())
                                .name(fidNameMap.get(fidEntry.getKey()))
                                .idType(VideoDeviceTreeVO.FID)
                                .subs(fidSubs)
                                .build());

                        List<VideoDeviceTreeVO> temSubs = fidEntry.getValue().stream().map(res ->
                                VideoDeviceTreeVO.builder()
                                        .videoDevice(res)
                                        .build())
                                .collect(Collectors.toList());
                        fidSubs.addAll(temSubs);
                    }
                }
            }
        }
        return resp;
    }


}
