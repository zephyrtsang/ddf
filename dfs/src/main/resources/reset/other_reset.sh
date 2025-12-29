#!/bin/bash

SERVER_ARRY=("ams" "dfs-scr" "tpm" "dfs-doc" "doc" "aps" "pms" "qms" "wms" "qms-product-inspection" "qms-process-inspection" "qms-aftersale-inspection")
# 循环次数等于数组长度
loop_count=${#SERVER_ARRY[@]}
 sleep 180
for ((i=0; i<loop_count; i++)); do
    SERVER="${SERVER_ARRY[$i]}"
    echo "正在初始化${SERVER}"
    docker restart ${SERVER}
 
done
sleep 180



