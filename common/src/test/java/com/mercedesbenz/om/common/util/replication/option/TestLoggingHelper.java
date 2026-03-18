package com.mercedesbenz.om.common.util.replication.option;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import lombok.Getter;
import org.slf4j.LoggerFactory;

class TestLoggingHelper {

  @Getter
  private Logger logger;
  private ListAppender<ILoggingEvent> listAppender;

  public static TestLoggingHelper create(Class<?> aClass) {
    TestLoggingHelper testLoggingHelper = new TestLoggingHelper();
    testLoggingHelper.init(aClass);
    return testLoggingHelper;
  }

  public void init(Class<?> aClass) {
    logger = (Logger) LoggerFactory.getLogger(aClass);
    logger.setLevel(Level.ALL);
    listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);
  }


  public boolean contains(String searchedMessage) {
    return listAppender.list.stream()
                            .map(ILoggingEvent::getFormattedMessage)
                            .anyMatch(searchedMessage::equals);
  }

  private TestLoggingHelper() {
  }
}
