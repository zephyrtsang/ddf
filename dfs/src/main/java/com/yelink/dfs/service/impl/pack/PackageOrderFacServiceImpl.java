package com.yelink.dfs.service.impl.pack;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.PackageOrderFacEntity;
import com.yelink.dfs.mapper.pack.PackageOrderFacMapper;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.pack.PackageOrderFacService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class PackageOrderFacServiceImpl extends ServiceImpl<PackageOrderFacMapper, PackageOrderFacEntity> implements PackageOrderFacService {

    @Resource
    private FacilitiesService facilitiesService;

    @Override
    public void add(PackageOrderEntity entity) {
        if (entity == null) {
            return;
        }
        //删除旧组员
        this.lambdaUpdate().eq(PackageOrderFacEntity::getPackageOrderId, entity.getId()).remove();
        List<PackageOrderFacEntity> list = new ArrayList<>();
        String fids = entity.getFids();
        if (StringUtils.isBlank(fids)) {
            return;
        }
        List<Integer> fidList = Arrays.stream(fids.split(Constants.SEP)).map(Integer::parseInt).collect(Collectors.toList());
        Map<Integer, FacilitiesEntity> facMap = facilitiesService.lambdaQuery().in(FacilitiesEntity::getFid, fidList).list()
                .stream().collect(Collectors.toMap(FacilitiesEntity::getFid, v -> v));
        fidList.forEach(fid -> {
            FacilitiesEntity facilitiesEntity = facMap.get(fid);
            if (facilitiesEntity == null) {
                throw new ResponseException("未找到工位，工位ID为：" + fid);
            }
            PackageOrderFacEntity build = PackageOrderFacEntity.builder().packageOrderId(entity.getId())
                    .packageOrderNumber(entity.getPackageOrderNumber()).fid(fid).fname(facilitiesEntity.getFname()).build();
            list.add(build);
        });
        //插入最新信息
        this.saveBatch(list);
    }

    @Override
    public List<PackageOrderFacEntity> getList(List<Integer> packageOrderIds) {
        return this.lambdaQuery().in(PackageOrderFacEntity::getPackageOrderId, packageOrderIds).list();
    }
}
