FROM registry-emea.app.corpintra.net/bbmor/or-base-java:0.0.1
ARG JAR_FILE=external-app/target/*.jar
ARG PODS_TLS_SECRET
ENV JAVA_OPTS="-Xms256m -Xmx512m"
USER root
COPY ${JAR_FILE} app.jar
COPY agent/dd-java-agent.jar dd-java-agent.jar
RUN chown -R jdkuser:jdkuser dd-java-agent.jar
RUN mkdir -p configs/
COPY common/src/main/resources/configs/ configs/
RUN chown -R jdkuser:jdkuser app.jar
#COPY ca-cert.crt $JAVA_HOME/lib/security
COPY external-app/certificate.pfx $JAVA_HOME/lib/security
RUN chown -R jdkuser:jdkuser $JAVA_HOME/lib/security
RUN \
    cd $JAVA_HOME/lib/security \
    && echo -e "$PODS_TLS_SECRET" | keytool -importkeystore -srckeystore certificate.pfx -srcstoretype pkcs12 -destkeystore java.keystore -storepass password
#    && keytool -keystore cacerts -storepass changeit -noprompt -trustcacerts -importcert -alias emailcert -file ca-cert.crt
USER jdkuser
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -javaagent:/dd-java-agent.jar -jar /app.jar"]