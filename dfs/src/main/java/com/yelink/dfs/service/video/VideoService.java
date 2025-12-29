package com.yelink.dfs.service.video;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.video.VideoEntity;
import com.yelink.dfs.entity.video.VideoPlayEntity;
import com.yelink.dfs.entity.video.dto.YelinkVideoDeviceDTO;
import com.yelink.dfs.entity.video.dto.YelinkVideoDeviceStreamInfoDTO;
import com.yelink.dfs.entity.video.vo.VideoDeviceTreeVO;

import java.util.List;

/**
 * @description: 视频设备接口
 * @author: shuang
 * @time: 2022/1/18
 */
public interface VideoService extends IService<VideoEntity> {


    /**
     * 条件分页查询
     * @param deviceName
     * @param deviceCode
     * @param current
     * @param size
     * @return
     */
    Page<VideoEntity> page(String deviceName, String deviceCode, Integer current, Integer size);

    /**
     * 视频回放
     * @param netIden
     * @param startTime
     * @param endTime
     * @param deviceCode
     * @return
     */
    VideoPlayEntity playback(String netIden,String startTime, String endTime, String deviceCode);

    /**
     * 直播
     * @param netIden
     * @param deviceCode
     * @return
     */
    VideoPlayEntity playLive(String netIden,String deviceCode);

    /**
     * 通过设备编号查询设备
     * @param deviceCode
     * @return
     */
    VideoEntity selectByDeviceCode(String deviceCode);

    /**
     * 请求视频云获取视频设备信息
     *
     * @param deviceSn
     * @return
     */
    YelinkVideoDeviceDTO getYelinkVideoDevice(String deviceSn);

    /**
     * 获取设备流信息
     *
     * @param deviceSn
     * @return
     */
    YelinkVideoDeviceStreamInfoDTO getYelinkVideoDeviceStreamInfo(String deviceSn);

    /**
     * 云台控制
     *
     * @param deviceCode 设备code
     * @param posX 转动速度，范围-100~100
     * @param posY 转动速度，范围-100~100
     * @param zoom 像素增加，缩小速度，范围-100~100
     * @return boolean
     */
    boolean control(String deviceCode, String posX, String posY, String zoom);

    /**
     * 保存视频设备信息和视频设备信息与大屏绑定关系
     * @param videoEntity
     */
    VideoEntity saveVideoEntity(VideoEntity videoEntity);

    /**
     * 更新视频设备信息和视频设备信息与大屏绑定关系
     * @param videoEntity
     */
    VideoEntity updateVideoEntityById(VideoEntity videoEntity);

    /**
     * 删除视频设备信息和视频设备信息与大屏绑定关系
     * @param id
     */
    void removeVideoEntityById(int id);

    /**
     * 按工厂模型树返回视频设备
     *
     * @return
     */
    List<VideoDeviceTreeVO> treeList();

}
