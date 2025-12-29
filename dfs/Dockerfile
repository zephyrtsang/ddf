FROM swr.cn-south-1.myhuaweicloud.com/extend/openjdk:21-jdk

#ARG JAR_FILE
COPY ./out/dfs/common-libs /opt/dfs/common-libs
COPY ./out/dfs/dfs-1.0.jar /opt/dfs/
#COPY ./src/main/resources/application.yml /opt/dfs/config/
COPY --from=swr.cn-south-1.myhuaweicloud.com/yelink_dfs/hengyunabc/arthas:4.0.5 /opt/arthas /opt/arthas

WORKDIR /opt/dfs
EXPOSE 8181

ARG SERVER_VERSION_VAR=1.0.0.1
ENV SERVER_VERSION=$SERVER_VERSION_VAR

CMD java ${JAVA_OPTS} -jar -Dfile.encoding=UTF-8 --add-opens java.base/sun.reflect.annotation=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED /opt/dfs/dfs-1.0.jar
