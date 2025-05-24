package ru.kpfu.itis.tomatoevents.aspects

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.context.annotation.Conditional
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty

@Aspect
@Component
@ConditionalOnProperty(name = ["aspect.enabled"], havingValue = "true")
class MethodCallCounterAspect {

    private val methodCallCount: MutableMap<String, AtomicInteger> = ConcurrentHashMap()

    @Around("execution(* ru.kpfu.itis.tomatoevents.service.*.*(..))")
    fun countMethodCalls(joinPoint: ProceedingJoinPoint): Any? {
        val methodName = joinPoint.signature.name
        val declaringType = joinPoint.signature.declaringType

        val key = "${declaringType.name}.$methodName"

        methodCallCount.computeIfAbsent(key) { AtomicInteger(0) }.incrementAndGet()

        return joinPoint.proceed()
    }

    fun getCallCountSnapshot(): Map<String, Int> {
        val snapshot = HashMap<String, Int>()
        methodCallCount.forEach { (key, value) -> snapshot[key] = value.get() }
        return snapshot
    }
}