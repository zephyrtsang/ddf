package com.yelink.dfs.manager;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

/**
 * @author xiong
 * @Date 2021/7/16 11:57
 */
@FeignClient(name = "video", url = "${video.requestHost}")
public interface YelinkVideoInterface {

    /**
     * 根据视频设备编号获取设备信息
     *
     * @param accessKeyId accessKeyId
     * @param signature 签名
     * @param timestamp
     * @param signatureNonce
     * @param params 参数
     * @return
     */
    @RequestMapping(value = "/api/v1/get/device/by/deviceSn", method = RequestMethod.POST)
    ResponseData getVideoDevice(@RequestHeader(value = "AccessKeyId") String accessKeyId,
                                @RequestHeader(value = "Signature") String signature,
                                @RequestHeader(value = "Timestamp") String timestamp,
                                @RequestHeader(value = "SignatureNonce") String signatureNonce,
                                @RequestBody Map<String, String> params);

    /**
     * 获取设备流信息
     *
     * @param accessKeyId accessKeyId
     * @param signature 签名
     * @param timestamp
     * @param signatureNonce
     * @param params 参数
     * @return
     */
    @RequestMapping(value = "/api/v1/get/device/streamInfo", method = RequestMethod.POST)
    ResponseData getVideoDeviceStreamInfo(@RequestHeader(value = "AccessKeyId") String accessKeyId,
                                          @RequestHeader(value = "Signature") String signature,
                                          @RequestHeader(value = "Timestamp") String timestamp,
                                          @RequestHeader(value = "SignatureNonce") String signatureNonce,
                                          @RequestBody Map<String, String> params);


    /**
     * 视频平台 查看视频回放
     * @param accessKeyId
     * @param signature
     * @param timestamp
     * @param signatureNonce
     * @param params
     * @param netIden
     * @return
     */
    @RequestMapping(value = "/api/v1/auth/user/back/play", method = RequestMethod.POST)
    ResponseData getVideoPlayback(@RequestHeader(value = "AccessKeyId") String accessKeyId,
                                  @RequestHeader(value = "Signature") String signature,
                                  @RequestHeader(value = "Timestamp") String timestamp,
                                  @RequestHeader(value = "SignatureNonce") String signatureNonce,
                                  @RequestBody Map<String, String> params,
                                  @RequestHeader(value = "Request-Network-Source") String netIden);

    /**
     * 获取回放信息接口
     * @param accessKeyId
     * @param signature
     * @param timestamp
     * @param signatureNonce
     * @param params
     * @param netIden
     * @return
     */
    @RequestMapping(value = "/api/v1/auth/user/play", method = RequestMethod.POST)
    ResponseData getVideoPlayLive(@RequestHeader(value = "AccessKeyId") String accessKeyId,
                                  @RequestHeader(value = "Signature") String signature,
                                  @RequestHeader(value = "Timestamp") String timestamp,
                                  @RequestHeader(value = "SignatureNonce") String signatureNonce,
                                  @RequestBody Map<String, String> params,
                                  @RequestHeader(value = "Request-Network-Source") String netIden);

    /**
     * 云台控制
     *
     * @param accessKeyId
     * @param signature
     * @param timestamp
     * @param signatureNonce
     * @param params
     * @return
     */
    @RequestMapping(value = "/api/v1/auth/ptz/control", method = RequestMethod.POST)
    ResponseData control(@RequestHeader(value = "AccessKeyId") String accessKeyId,
                         @RequestHeader(value = "Signature") String signature,
                         @RequestHeader(value = "Timestamp") String timestamp,
                         @RequestHeader(value = "SignatureNonce") String signatureNonce,
                         @RequestBody Map<String, String> params);
}
