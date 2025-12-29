package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportDeviceVO;
import com.yelink.dfs.entity.model.vo.LogDeviceVO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Component
public class ExcelDeviceServiceImpl implements ModelExcelService {
    @Resource
    private DeviceService deviceService;


    @Override
    public String sheetName() {
        return "设备";
    }

    @Override
    public int prior() {
        return 6;
    }

    @Override
    public int sort() {
        return 80;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return deviceService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<DeviceEntity> devices = deviceService.list();
        deviceService.showName(devices);
        return devices.stream().map(device -> {
            ExportDeviceVO r = JacksonUtil.convertObject(device, ExportDeviceVO.class);
            r.setMaintainerNickname(device.getMaintainerName());
            return r;
        }).collect(Collectors.toList());

    }

    @Override
    public Class<?> exportClass() {
        return ExportDeviceVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogDeviceVO.class;
    }
}
