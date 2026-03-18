package com.mercedesbenz.om.internal.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("execution(* com.mercedesbenz.om.internal.contoller..*.*(..))")
    public Object aroundLogs(ProceedingJoinPoint point) throws Throwable {
        String methodWithPackageName = extractMethodWithPackageName(point.getSignature().toString());
        long startTime = System.currentTimeMillis();
        log.info("Execution started for Method:" + methodWithPackageName);
        Object object = point.proceed();
        log.info("Execution ended for Method:" + methodWithPackageName);
        long endtime = System.currentTimeMillis();
        log.info("Method Name: " + methodWithPackageName + ". Time taken for Execution is : " + (endtime - startTime) + "ms");
        return object;
    }

    private String extractMethodWithPackageName(String input) {
        String name[] = input.split("\\(");
        String split[] = name[0].replace("\\(", "").replace("\\)", "").split(" ");
        return split[1];
    }


}
