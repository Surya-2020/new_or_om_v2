FROM registry-emea.app.corpintra.net/bbmor/or-base-java:0.0.1
ARG JAR_FILE=dc-app/target/*.jar
ARG PODS_TLS_SECRET
USER root
COPY ${JAR_FILE} om-dc-app-0.0.1-SNAPSHOT.jar
COPY agent/dd-java-agent.jar dd-java-agent.jar
RUN mkdir -p configs/
RUN mkdir -p data/
COPY common/src/main/resources/configs/ configs/
RUN chown -R jdkuser:jdkuser dd-java-agent.jar
RUN chown -R jdkuser:jdkuser om-dc-app-0.0.1-SNAPSHOT.jar
COPY dc-app/certificate.pfx $JAVA_HOME/lib/security
RUN chown -R jdkuser:jdkuser $JAVA_HOME/lib/security
RUN \
    cd $JAVA_HOME/lib/security \
    && echo -e "$PODS_TLS_SECRET" | keytool -importkeystore -srckeystore certificate.pfx -srcstoretype pkcs12 -destkeystore java.keystore -storepass password
#USER jdkuser
ENTRYPOINT ["java","-javaagent:/dd-java-agent.jar","-jar","/om-dc-app-0.0.1-SNAPSHOT.jar"]