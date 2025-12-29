package com.yelink.dfs.service.impl.device;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceOperateLogEntity;
import com.yelink.dfs.entity.device.dto.DeviceOperateLogDTO;
import com.yelink.dfs.entity.device.dto.DeviceOperateLogSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceOperateLogVO;
import com.yelink.dfs.mapper.device.DeviceOperateLogMapper;
import com.yelink.dfs.service.device.DeviceOperateLogService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.IpUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class DeviceOperateLogServiceImpl extends ServiceImpl<DeviceOperateLogMapper, DeviceOperateLogEntity> implements DeviceOperateLogService {

    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private SysUserService sysUserService;

    @Override
    public void insertOperateLog(DeviceOperateLogDTO dto) {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if(requestAttributes == null) {
            return;
        }
        HttpServletRequest request = (HttpServletRequest) requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);
        assert request != null;
        String url = request.getRequestURI();
        String ip = IpUtil.getRemoteIp(request);
        String username = userAuthenService.getUsername();
        DeviceOperateLogEntity one = DeviceOperateLogEntity.builder()
                .deviceId(dto.getDeviceId())
                .appName(dto.getAppName())
                .pageName(dto.getPageName())
                .operateTarget(dto.getOperateTarget())
                .operateContent(dto.getOperateContent())
                .ip(ip)
                .url(url)
                .createBy(username)
                .createTime(new Date())
                .build();
        this.save(one);
    }

    @Override
    public Page<DeviceOperateLogVO> getPage(DeviceOperateLogSelectDTO dto) {
        LambdaQueryWrapper<DeviceOperateLogEntity> wrapper = Wrappers.lambdaQuery(DeviceOperateLogEntity.class);
        wrapper.eq(dto.getDeviceId() != null, DeviceOperateLogEntity::getDeviceId, dto.getDeviceId());
        wrapper.ge(dto.getStartTime() != null, DeviceOperateLogEntity::getCreateTime, dto.getStartTime());
        wrapper.lt(dto.getEndTime() != null, DeviceOperateLogEntity::getCreateTime, dto.getEndTime());
        wrapper.eq(StringUtils.isNotEmpty(dto.getCreateBy()), DeviceOperateLogEntity::getCreateBy, dto.getCreateBy());
        wrapper.like(StringUtils.isNotEmpty(dto.getAppName()), DeviceOperateLogEntity::getAppName, dto.getAppName());
        wrapper.like(StringUtils.isNotEmpty(dto.getPageName()), DeviceOperateLogEntity::getPageName, dto.getPageName());
        wrapper.like(StringUtils.isNotEmpty(dto.getOperateTarget()), DeviceOperateLogEntity::getOperateTarget, dto.getOperateTarget());
        wrapper.like(StringUtils.isNotEmpty(dto.getOperateContent()), DeviceOperateLogEntity::getOperateContent, dto.getOperateContent());

        wrapper.orderByDesc(DeviceOperateLogEntity::getId);
        // 查询
        Page<DeviceOperateLogEntity> originPage = page(dto.sortPage(), wrapper);
        // 转换
        Page<DeviceOperateLogVO> page = JacksonUtil.convertPage(originPage, DeviceOperateLogVO.class);
        showName(page.getRecords());
        return page;
    }

    private void showName(List<DeviceOperateLogVO> records) {
        if(CollUtil.isEmpty(records)) {
            return;
        }
        // 设备
        List<Integer> deviceIds = records.stream().map(DeviceOperateLogVO::getDeviceId).distinct().collect(Collectors.toList());
        List<DeviceEntity> devices = deviceService.listByIds(deviceIds);
        Map<Integer, DeviceEntity> deviceIdMap = devices.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, Function.identity()));
        // 用户
        List<String> usernames = records.stream().map(DeviceOperateLogVO::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(usernames);
        for (DeviceOperateLogVO record : records) {
            DeviceEntity device = deviceIdMap.get(record.getDeviceId());
            if(device != null) {
                record.setDeviceName(device.getDeviceName());
                record.setDeviceCode(device.getDeviceCode());
            }
            record.setCreateByName(userNameNickMap.get(record.getCreateBy()));
        }
    }
}
