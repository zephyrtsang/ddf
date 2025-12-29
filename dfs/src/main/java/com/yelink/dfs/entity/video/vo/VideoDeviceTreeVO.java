package com.yelink.dfs.entity.video.vo;

import com.yelink.dfs.entity.video.VideoEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/12/14 11:07
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoDeviceTreeVO {
    public static final String AID = "aid";
    public static final String GID  = "gid";
    public static final String LINE_ID = "lineId";
    public static final String FID = "fid";

    /**
     * 地区id.
     *   厂区id、车间id、产线id或工位id
     */
    private Integer id;
    /**
     * 地区id对应的名称
     *  产区名称、车间名称、产线名称或工位名称
     */
    private String name;
    /**
     * id的类型：aid/gid/lindId/fid
     */
    private String idType;

    /**
     * 视频设备
     * 地区为空时, 有值
     */
    private VideoEntity videoDevice;

    private List<VideoDeviceTreeVO> subs;

}
