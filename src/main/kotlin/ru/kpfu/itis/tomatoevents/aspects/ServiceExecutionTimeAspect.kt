package ru.kpfu.itis.tomatoevents.aspects

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

@Aspect
@Component
@ConditionalOnProperty(name = ["aspect.enabled"], havingValue = "true")
class ServiceExecutionTimeAspect {

    private val log = LoggerFactory.getLogger(ServiceExecutionTimeAspect::class.java)

    @Around("execution(* ru.kpfu.itis.tomatoevents.service.*.*(..))")
    fun measureExecutionTime(joinPoint: ProceedingJoinPoint): Any? {
        val startTime = System.currentTimeMillis()

        return try {
            joinPoint.proceed()
        } finally {
            val duration = System.currentTimeMillis() - startTime

            val className = joinPoint.target::class.java.name
            val methodName = joinPoint.signature.name

            log.info("Service method: $className.$methodName executed in $duration ms")
        }
    }
}