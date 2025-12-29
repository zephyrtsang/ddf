package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.notice.LocationMachineWebSocketHistoryEntity;
import com.yelink.dfs.entity.notice.WebSocketHistoryEntity;
import com.yelink.dfs.entity.notice.dto.SocketSelectDTO;
import com.yelink.dfs.mapper.notice.LocationMachineWebSocketHistoryMapper;
import com.yelink.dfs.service.notice.LocationMachineWebSocketHistoryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-10 21:05
 */
@Service
public class LocationMachineWebSocketHistoryServiceImpl extends ServiceImpl<LocationMachineWebSocketHistoryMapper, LocationMachineWebSocketHistoryEntity> implements LocationMachineWebSocketHistoryService {

    @Resource
    private UserAuthenService userAuthenService;
    /**
     * 查询消息历史
     * SELECT * FROM `dfs_web_socket_history`
     * WHERE
     * ((
     * 	1=1
     * 	and topic = 'workOrderStateMsgWorkCenter'
     * 	and tag in ('1', '+')
     * )
     * or
     * (
     * 	1=1
     * 	and topic = 'workOrderStateMsgLine'
     * 	and (
     * 		tag in ('null', '+')
     * 		or tag is null
     * 	)
     * ))
     * AND
     * users like '%admin%'
     * ORDER BY id desc
     *
     * @param dto 入参
     * @return 历史消息
     */
    @Override
    public Page<LocationMachineWebSocketHistoryEntity> listHistory(SocketSelectDTO dto) {
        if (dto.getCurrent() == null || dto.getSize() == null) {
            return new Page<>();
        }
        List<String> originTopicList = Optional.ofNullable(dto.getTopicList()).orElse(new ArrayList<>());
        // 兼容以前的
        originTopicList.add(dto.getTopic());
        List<String> topicList = originTopicList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if(topicList.isEmpty()) {
            return new Page<>();
        }
        // 查所有主题
        LambdaQueryWrapper<LocationMachineWebSocketHistoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w1 -> {
            for(String topic: topicList) {
                String[] split = topic.split(Constant.BACKSLASH);
                String preTopic = split[0];
                boolean hasTag = split.length > 1;
                // 可能存在 字符串 'null'
                String tag = hasTag? split[1] : Constant.NULL;
                w1.or(w2 -> w2
                        .eq(LocationMachineWebSocketHistoryEntity::getTopic, preTopic)
                        .and(o ->o
                                .in(LocationMachineWebSocketHistoryEntity::getTag, Arrays.asList(Constant.PLUS, tag))
                                // 没有tag时, 条件:或 is null
                                .or(!hasTag, i -> i.isNull(LocationMachineWebSocketHistoryEntity::getTag))
                        )
                );
            }
        });
        wrapper.and(w1 -> {
            w1.isNull(LocationMachineWebSocketHistoryEntity::getUsers);
            if(Boolean.TRUE.equals(dto.getCheckSelf())) {
                w1.or().like(LocationMachineWebSocketHistoryEntity::getUsers, userAuthenService.getUsername());
            }
        });
        wrapper.orderByDesc(LocationMachineWebSocketHistoryEntity::getId);
        return this.page(new Page<>(dto.getCurrent(), dto.getSize()),wrapper);
    }
}
