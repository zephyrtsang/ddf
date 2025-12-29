package com.yelink.dfs.service.impl.shift;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.shift.ShiftCountEntity;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.entity.shift.ShiftInputFinishDTO;
import com.yelink.dfs.mapper.shift.ShiftCountMapper;
import com.yelink.dfs.service.shift.ShiftCountService;
import com.yelink.dfs.service.shift.ShiftService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/2/18
 */
@Service
@AllArgsConstructor
public class ShiftCountServiceImpl extends ServiceImpl<ShiftCountMapper, ShiftCountEntity> implements ShiftCountService {

    private ShiftService shiftService;

    @Override
    public ShiftInputFinishDTO getCurrentShiftCount() {
        ShiftDTO shift = shiftService.getShitByCurrentTime();
        List<ShiftCountEntity> list = this.lambdaQuery()
                .eq(ShiftCountEntity::getRecordDate, shift.getRecordDate())
                .eq(ShiftCountEntity::getShiftId, shift.getId()).list();
        Double finish = list.stream().filter(o -> o.getFinishCount() != null).mapToDouble(ShiftCountEntity::getFinishCount).sum();
        Double input = list.stream().filter(o -> o.getInput() != null).mapToDouble(ShiftCountEntity::getInput).sum();
        return ShiftInputFinishDTO.builder().finishCount(finish).input(input).build();
    }
}
