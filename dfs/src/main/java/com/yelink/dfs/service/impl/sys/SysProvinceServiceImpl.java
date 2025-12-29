package com.yelink.dfs.service.impl.sys;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.sys.SysAreaEntity;
import com.yelink.dfs.entity.sys.SysCityEntity;
import com.yelink.dfs.entity.sys.SysProvinceEntity;
import com.yelink.dfs.mapper.sys.SysProvinceMapper;
import com.yelink.dfs.service.sys.SysAreaService;
import com.yelink.dfs.service.sys.SysCityService;
import com.yelink.dfs.service.sys.SysProvinceService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 省份表(SysProvince)表服务实现类
 *
 * @author makejava
 * @since 2024-01-04 09:13:49
 */
@Service
public class SysProvinceServiceImpl extends ServiceImpl<SysProvinceMapper, SysProvinceEntity> implements SysProvinceService {
    @Resource
    private SysCityService sysCityService;
    @Resource
    private SysAreaService sysAreaService;

    @Override
    public List<SysProvinceEntity> listProvinceCityArea() {
        List<SysProvinceEntity> provinceList = this.list();
        List<SysCityEntity> cityList = sysCityService.list();
        List<SysAreaEntity> areaList = sysAreaService.list();
        for (SysCityEntity sysCity : cityList) {
            sysCity.setAreaList(areaList.stream().filter(area -> area.getPid().equals(sysCity.getId())).collect(Collectors.toList()));
        }
        for (SysProvinceEntity sysProvince : provinceList) {
            sysProvince.setCityList(cityList.stream().filter(city -> city.getPid().equals(sysProvince.getId())).collect(Collectors.toList()));
        }
        return provinceList;
    }
}

