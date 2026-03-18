#start.sh
java -javaagent:/dd-java-agent.jar -jar /public-api.jar &
java -javaagent:/dd-java-agent.jar -jar /internal-app.jar
