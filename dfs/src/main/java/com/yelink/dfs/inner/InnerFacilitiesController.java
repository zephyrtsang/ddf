package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfscommon.api.dfs.FacilitiesInterface;
import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2022/7/28 12:01
 */
@AllArgsConstructor
@RestController
public class InnerFacilitiesController implements FacilitiesInterface {

    private FacilitiesService facilitiesService;

    @Override
    public ResponseData getListByLindIds(WorkOrderReqDTO dto) {
        List<FacilitiesEntity> list = facilitiesService.getListByLindIds(dto.getLineIds());
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getListByFids(List<Integer> fids) {
        LambdaQueryWrapper<FacilitiesEntity> qw = new LambdaQueryWrapper<>();
        qw.in(FacilitiesEntity::getFid, fids);
        List<FacilitiesEntity> list = facilitiesService.list(qw);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getListByFacNames(List<String> facNames) {
        LambdaQueryWrapper<FacilitiesEntity> qw = new LambdaQueryWrapper<>();
        qw.in(FacilitiesEntity::getFname, facNames);
        List<FacilitiesEntity> list = facilitiesService.list(qw);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getIsCalConcurrently(Integer fid) {
        return ResponseData.success(facilitiesService.getIsCalConcurrently(fid));
    }

    /**
     * 根据工位facName查询工位ID
     *
     * @param facCode
     * @return
     */
    @Override
    public ResponseData getByFacCode(String facCode) {
        if (StringUtils.isNotBlank(facCode)) {
            FacilitiesEntity facilitiesEntity = facilitiesService.lambdaQuery()
                    .eq(FacilitiesEntity::getFcode, facCode).last("limit 1").one();
            Integer fid = facilitiesEntity == null ? null : facilitiesEntity.getFid();
            return ResponseData.success(fid);
        }
        return ResponseData.fail();
    }

    @Override
    public ResponseData getNameByFacCode(String facCode) {
        if (StringUtils.isNotBlank(facCode)) {
            FacilitiesEntity facilitiesEntity = facilitiesService.lambdaQuery()
                    .select(FacilitiesEntity::getFname)
                    .eq(FacilitiesEntity::getFcode, facCode)
                    .last("limit 1")
                    .one();
            String fname = facilitiesEntity == null ? null : facilitiesEntity.getFname();
            return ResponseData.success(fname,"请求成功");
        }
        return ResponseData.fail();
    }
}
