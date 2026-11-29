
package com.itheima.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class MyAspect1 {

    // 定义切入点
    @Pointcut("execution(* com.itheima.service.impl.*.*(..))")
    private void pt() {}

    // 1. 前置通知：目标方法执行之前运行
    @Before("pt()")
    public void before() {
        log.info("before ...");
    }

    // 2. 环绕通知：目标方法执行之前、之后运行
    @Around("pt()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        log.info("around ... before ...");

        // 执行目标方法
        Object result = pjp.proceed();

        log.info("around ... after ...");
        return result;
    }

    // 3. 返回后通知：目标方法正常执行完成后运行
    @AfterReturning("pt()")
    public void afterReturning() {
        log.info("afterReturning ...");
    }

    // 4. 异常通知：目标方法抛出异常时运行
    @AfterThrowing("pt()")
    public void afterThrowing() {
        log.info("afterThrowing ...");
    }

    // 5. 最终通知：目标方法执行结束后都会运行
    @After("pt()")
    public void after() {
        log.info("after ...");
    }
}
