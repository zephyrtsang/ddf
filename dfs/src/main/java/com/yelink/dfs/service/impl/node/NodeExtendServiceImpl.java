package com.yelink.dfs.service.impl.node;

import com.yelink.dfs.constant.node.NodeFieldDataSourceEnum;
import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;
import com.yelink.dfs.service.node.NodeDefinitionService;
import com.yelink.dfs.service.node.NodeExtendService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-25 15:49
 */
@Service
@AllArgsConstructor
public class NodeExtendServiceImpl implements NodeExtendService {

    private NodeDefinitionService nodeDefinitionService;

    /**
     * 通过数据源获取数据列表
     *
     * @param dataSource
     * @param entity
     * @return
     */
    @Override
    public List<String> getFledValues(String dataSource, NodeProcessReportRecordEntity entity) {
        //参数
        HashMap<String, String> paramMap = new HashMap<>();
        paramMap.put(NodeFieldDataSourceEnum.EXCEPTION.getCode(), entity.getNodeDefinitionCode());

        //方法
        Map<String, Function<String, List<String>>> map = new HashMap<>();
        map.put(NodeFieldDataSourceEnum.EXCEPTION.getCode(), this::getExceptionList);

        Function<String, List<String>> function = map.get(dataSource);
        return function.apply(paramMap.get(dataSource));
    }

    /**
     * 获取异常列表
     *
     * @param nodeDefinitionCode
     * @return
     */
    private List<String> getExceptionList(String nodeDefinitionCode) {
        return nodeDefinitionService.getExceptionListByDefineCode(nodeDefinitionCode);
    }
    
}
