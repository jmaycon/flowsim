package edu.jmaycon.flowsim.framework.service;

import edu.jmaycon.flowsim.framework.engine.ProcessingUtils;
import edu.jmaycon.flowsim.framework.event.FlowEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class FlowLifecycleAspect {

	private final ApplicationEventPublisher eventPublisher;

	@Around("@annotation(org.springframework.context.event.EventListener) && args(event,..)")
	public Object manageFlowLifecycle(ProceedingJoinPoint joinPoint, FlowEvent event) throws Throwable {
		String methodName = joinPoint.getSignature().getName();
		log.debug("Intercepted event listener for node: {} in method: {}", event.nodeId(), methodName);

		// Initial delay for UI sequencing
		ProcessingUtils.simulateProcessingTime(700);

		try {
			event.start(eventPublisher);

			// Delay before actual work
			ProcessingUtils.simulateProcessingTime(700);

			Object result = joinPoint.proceed();
			event.end(eventPublisher);
			return result;
		} catch (Throwable t) {
			log.error("Error executing node {} in method {}: {}", event.nodeId(), methodName, t.getMessage());
			event.error(eventPublisher, methodName, t);
			throw t;
		}
	}
}
