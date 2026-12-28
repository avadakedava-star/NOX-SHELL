# 基础镜像，可以先执行 docker pull openjdk:17-jdk-slim
FROM openjdk:17-jdk-slim

# 配置
ENV PARAMS=""

# 时区
ENV TZ=PRC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 添加应用
ADD target/nox-shell-server-app.jar /nox-shell-server-app.jar

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -jar /nox-shell-server-app.jar $PARAMS"]
