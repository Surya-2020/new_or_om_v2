FROM registry-emea.app.corpintra.net/bbmor/or-base-java:0.0.1
ARG PUBLIC_API=public-api/target/*.jar
ARG INTERNAL_APP=internal-app/target/*.jar
ARG EXTERNAL_APP=external-app/target/*.jar
ARG RPA=rpa/target/*.jar

USER root
COPY ${PUBLIC_API} api.jar
COPY ${INTERNAL_APP} app.jar
COPY ${EXTERNAL_APP} app.jar
COPY ${RPA} app.jar
COPY start.sh start.sh

RUN chown -R jdkuser:jdkuser dd-java-agent.jar
RUN chown -R jdkuser:jdkuser api.jar
RUN chown -R jdkuser:jdkuser app.jar

USER jdkuser
ENTRYPOINT ["start.sh"]
