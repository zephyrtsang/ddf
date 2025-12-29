package com.yelink.dfs.entity.sys.vo;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.google.common.collect.Maps;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.mapper.sys.TableMapper;
import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 表列属性的工具
 * 用于推断某个属性的值
 * @author idea
 */
@Data
@Slf4j
@ToString
public class TableColumnSchemaHelper {
    /**
     * 字段名-元数据 Map
     */
    private Map<String, TableColumnVO>  columnGroup = Maps.newHashMap();

    private TableMapper tableMapper = SpringUtil.getBean(TableMapper.class);

    public TableColumnSchemaHelper(String sql) throws JSQLParserException {
        if(StringUtils.isBlank(sql)) {
            return;
        }
        // 1. 分析表名
        Statement statement = CCJSqlParserUtil.parse(sql);
        // 提取表名
        TablesNamesFinder tablesNamesFinder = new TablesNamesFinder();
        // 元素可能包含 库名
        List<String> tableList = tablesNamesFinder.getTableList(statement);
        List<String> tableNames = tableList.stream().filter(StringUtils::isNotBlank).map(e -> {
            String[] split = e.replaceAll("`", "").split("\\.");
            if (split.length > 1) {
                return split[split.length - 1];
            } else {
                return e;
            }
        }).distinct().collect(Collectors.toList());
        if(CollUtil.isEmpty(tableNames)) {
            return;
        }
        // 2. 定义临时视图, 可以查出各个字段的类型, 再删除临时表
        List<TableColumnVO> viewMetaDate;
        try {
            String tempViewName = "temp_view_" + System.currentTimeMillis();
            tableMapper.executeSql(String.format("CREATE VIEW %s AS %s", tempViewName, sql));
            viewMetaDate = tableMapper.getViewMetaDate(tempViewName);
            tableMapper.executeSql("DROP VIEW " + tempViewName);
            columnGroup = viewMetaDate.stream().collect(Collectors.toMap(TableColumnVO::getColumnName, Function.identity()));
        } catch (Exception e) {
            log.error("[SchemaHelper]尝试获取[sql元数据] 失败", e);
            return;
        }
        // 3. 补全注释（这里并不能精准匹配，只能给出近似的）
        List<String> missCommentColumn = viewMetaDate.stream().filter(e -> StringUtils.isBlank(e.getColumnComment())).map(TableColumnVO::getColumnName).collect(Collectors.toList());
        try {
            if(CollUtil.isNotEmpty(missCommentColumn)) {
                // 查询原表表字段
                List<TableColumnVO> tmp = tableMapper.listTableColumn(tableNames, missCommentColumn);
                // 分组
                Map<String, List<TableColumnVO>> columnGroupTmp = tmp.stream().collect(Collectors.groupingBy(TableColumnVO::getColumnName));
                // 所有非空评论中，评分最高的
                Map<String, String> optimalComment = columnGroupTmp.entrySet().stream().collect(
                        Collectors.toMap(
                                Map.Entry::getKey,
                                e -> e.getValue().stream()
                                        .filter(o -> StringUtils.isNotBlank(o.getColumnComment()))
                                        .max(Comparator.comparing(TableColumnVO::getColumnScore)).map(TableColumnVO::getColumnComment).orElse("")
                        )
                );
                optimalComment.forEach((columnName, comment) -> {
                    TableColumnVO vo = columnGroup.get(columnName);
                    if(vo != null) {
                        vo.setColumnComment(comment);
                    }
                });
            }
        }catch (Exception e) {
            log.error("[SchemaHelper]尝试补充[字段注释] 失败", e);
        }
    }

    public String getFieldName(String columnName) {
        return Optional.ofNullable(columnGroup.get(columnName))
                .map(TableColumnVO::getColumnComment)
                .orElse(null);
    }
    public String getFieldType(String columnName) {
        return Optional.ofNullable(columnGroup.get(columnName)).flatMap(e -> Optional.ofNullable(TableFieldTypeEnum.getEnumByType(e.getDataType())).map(TableFieldTypeEnum::getType))
                .orElse(null);
    }


    public Integer getFieldLength(String columnName) {
        return Optional.ofNullable(columnGroup.get(columnName))
                .map(e -> e.getCharacterMaximumLength() != null? e.getCharacterMaximumLength() : e.getNumericPrecision())
                .orElse(null);
    }

    public Integer getFieldPoint(String columnName) {
        return Optional.ofNullable(columnGroup.get(columnName))
                .map(TableColumnVO::getNumericScale)
                .orElse(null);
    }

    public String getFieldDefaultValue(String columnName) {
        return Optional.ofNullable(columnGroup.get(columnName))
                .map(TableColumnVO::getColumnDefault)
                .orElse(null);
    }

}
