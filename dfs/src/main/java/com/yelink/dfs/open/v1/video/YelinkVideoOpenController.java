package com.yelink.dfs.open.v1.video;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.video.VideoEntity;
import com.yelink.dfs.open.v1.video.dto.YelinkVideoInsertDTO;
import com.yelink.dfs.open.v1.video.dto.YelinkVideoUpdatetDTO;
import com.yelink.dfs.service.video.VideoService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * 视频相关请求
 *
 * @author shuang
 * @Date 2021/7/16 9:57
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/open/videos")
@Tag(name = "设备设施中心/V1/视频接口")
public class YelinkVideoOpenController extends BaseController {

    private final VideoService videoService;


    @GetMapping("/list")
    @Operation(summary = "查询视频设备列表", description = "查询视频设备列表")
    @Parameters({
            @Parameter(name = "deviceName", description = "设备名称"),
            @Parameter(name = "deviceCode", description = "设备编号"),
            @Parameter(name = "current", description = "当前页"),
            @Parameter(name = "size", description = "每页显示条数")
    })
    public Result<PageResult<VideoEntity>> list(@RequestParam(value = "deviceName", required = false) String deviceName,
                                                @RequestParam(value = "deviceCode", required = false) String deviceCode,
                                                @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
                                                @RequestParam(value = "size", required = false, defaultValue = "100") Integer size) {
        Page<VideoEntity> page = videoService.page(deviceName, deviceCode, current, size);
        return Result.success(page);
    }

    /**
     * 查询全部视频设备
     */
    @GetMapping("/all")
    public Result<List<VideoEntity>> all() {
        return Result.success(videoService.list());
    }

    @Operation(summary = "通过设备code查询设备", description = "通过设备code查询设备")
    @Parameters({
            @Parameter(name = "deviceCode", description = "设备code")
    })
    @GetMapping("/select")
    public Result<VideoEntity> selectByDeviceCode(@RequestParam String deviceCode) {
        VideoEntity videoEntity = videoService.selectByDeviceCode(deviceCode);
        return Result.success(videoEntity);
    }


    @PostMapping("/add")
    @Operation(summary = "新增视频设备", description = "新增视频设备")
    public Result<VideoEntity> add(@RequestBody @Validated YelinkVideoInsertDTO yelinkVideoInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        yelinkVideoInsertDTO.setAddTime(new Date());
        VideoEntity videoEntity = videoService.saveVideoEntity(JacksonUtil.convertObject(yelinkVideoInsertDTO, VideoEntity.class));
        return Result.success(videoEntity);
    }


    @PostMapping("/update")
    @Operation(summary = "更新视频设备", description = "更新视频设备")
    public Result<VideoEntity> update(@RequestBody @Validated YelinkVideoUpdatetDTO yelinkVideoUpdatetDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        VideoEntity videoEntity = videoService.updateVideoEntityById(JacksonUtil.convertObject(yelinkVideoUpdatetDTO, VideoEntity.class));
        return Result.success(videoEntity);
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @PutMapping("/delete/{id}")
    @Operation(summary = "删除视频设备")
    @Parameter(name = "id", description = "Pad ID", required = true)
    public Result delete(@PathVariable String id) {
        if (StringUtils.isNumeric(id)) {
            videoService.removeVideoEntityById(Integer.parseInt(id));
        }
        return Result.success();
    }

    /**
     * 查询采集设备详情
     *
     */
    @Parameters({
            @Parameter(name = "code", description = "采集设备编号")
    })
    @Operation(summary = "查询采集设备详情", description = "查询采集设备详情")
    @GetMapping("/detail")
    public Result<VideoEntity> getSchemeDetail(@RequestParam(value = "code") String code) {
        QueryWrapper<VideoEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(VideoEntity::getDeviceCode, code);
        return Result.success(videoService.getOne(queryWrapper));
    }

    /**
     * 根据id查询采集设备详情
     *
     */
    @Parameters({
            @Parameter(name = "eui", description = "采集设备id")
    })
    @Operation(summary = "根据id查询采集设备详情", description = "根据id查询采集设备详情")
    @GetMapping("/detail/{id}")
    public Result<VideoEntity> getSchemeDetailById(@PathVariable Integer id) {
        QueryWrapper<VideoEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(VideoEntity::getId, id);
        return Result.success(videoService.getOne(queryWrapper));
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            videoEquipment.add：新增视频设备
            videoEquipment.update：修改视频设备
            videoEquipment.delete：删除视频设备
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增视频设备", description = "videoEquipment.add"),
                    @Parameter(name = "修改视频设备", description = "videoEquipment.update"),
                    @Parameter(name = "删除视频设备", description = "videoEquipment.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<VideoEntity>> message() {
        return KafkaMessageResult.success();
    }

//
//    /**
//     * 视频回放
//     *
//     * @param netIden    网络标识
//     * @param startTime
//     * @param endTime
//     * @param deviceCode
//     * @return
//     */
//    @GetMapping("/back/play")
//    public Result getVideoPlayback(@RequestHeader(value = "Request-Network-Source", required = false) String netIden,
//                                         @RequestParam(value = "startTime") String startTime,
//                                         @RequestParam(value = "endTime") String endTime,
//                                         @RequestParam(value = "deviceCode") String deviceCode) {
//        VideoPlayEntity videoPlayEntity = videoService.playback(netIden, startTime, endTime, deviceCode);
//        if (videoPlayEntity == null) {
//            return Result.fail();
//        }
//        return Result.success(videoPlayEntity);
//    }
//
//    /**
//     * 直播
//     *
//     * @param deviceCode
//     * @return
//     */
//    @GetMapping("/live/play")
//    public Result getVideoPlayback(@RequestHeader(value = "Request-Network-Source", required = false) String netIden,
//                                         @RequestParam(value = "deviceCode") String deviceCode) {
//        VideoPlayEntity videoPlayEntity = videoService.playLive(netIden, deviceCode);
//        if (videoPlayEntity == null) {
//            return Result.fail();
//        }
//        return Result.success(videoPlayEntity);
//    }


}
