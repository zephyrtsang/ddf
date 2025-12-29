package com.yelink.dfs.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

/**
 * @author yejiarun
 * @description: 生成设备指标sql工具
 * @date 2021/8/17 16:32
 */
@Slf4j
public class DeviceFieldSqlUtil {

    private static void writeToFile(String filepath, Map<String, String> map) {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(filepath))) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                String field = entry.getKey();
                String fieldName = entry.getValue();
                String splitLine = "\n" + "\n" + "\n" + "###########" + fieldName + "记录表" + "\n";
                bufferedWriter.write(splitLine);

                String fieldSql = getFieldSql(field, fieldName);
                bufferedWriter.write(fieldSql);
            }
           log.info("写入完成!");
        } catch (IOException e) {
            log.error("写入异常！",e);
        }
    }

    private static String getFieldSql(String field, String fieldName) {
        String smallHumpField = toSmallHump(field);
        if (StringUtils.isBlank(smallHumpField)) {
            return smallHumpField;
        }
        String str = smallHumpField.toLowerCase();
        String tableName = "dfs_record_device_" + str;
        String tableCname = fieldName + "记录表";

        String sql = "CREATE TABLE `" + tableName + "` (\n" +
                "  `id` int NOT NULL AUTO_INCREMENT COMMENT '记录id',\n" +
                "  `device_id` int DEFAULT NULL COMMENT '设施id',\n" +
                "  `" + str + "` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '" + fieldName + "',\n" +
                "  `batch` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '批次号',\n" +
                "  `time` datetime DEFAULT NULL COMMENT '记录时间',\n" +
                "  PRIMARY KEY (`id`) USING BTREE,\n" +
                "  KEY `time` (`time`) USING BTREE,\n" +
                "  KEY `device_id` (`device_id`) USING BTREE\n" +
                ") ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='" + tableCname + "';" + "\n" +
                "\n" +
                "\n";

        String sql_1h = sql.replace(tableName, tableName + "_1h");
        String sql_5min = sql.replace(tableName, tableName + "_5min");
        String sql_20min = sql.replace(tableName, tableName + "_20min");

        StringBuilder builder = new StringBuilder(sql);
        builder.append(sql_5min);
        builder.append(sql_20min);
        builder.append(sql_1h);

        return builder.toString();

    }

    private static String toSmallHump(String field) {
        StringBuilder title = new StringBuilder();
        for (int i = 0; i < field.length(); i++) {
            char c = field.charAt(i);
            if (Character.isUpperCase(c)) {
                title.append("_");
            }
            title.append(c);
        }
        return title.toString();
    }

}
