package edu.jmaycon.flowsim.framework.engine;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProcessingUtils {

	public static void simulateProcessingTime(long ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			log.warn(e.getMessage(), e);
		}
	}

	public static List<Map<String, String>> convertToResultMap(Object result) {
		if (result == null) {
			return List.of();
		}
		if (result instanceof List<?> list) {
			return list.stream().map(ProcessingUtils::objectToMap).toList();
		}
		return List.of(objectToMap(result));
	}

	private static Map<String, String> objectToMap(Object obj) {
		if (obj instanceof Map<?, ?> map) {
			Map<String, String> result = new LinkedHashMap<>();
			map.forEach((k, v) -> result.put(String.valueOf(k), String.valueOf(v)));
			return result;
		}
		Map<String, String> result = new LinkedHashMap<>();
		result.put("Result", String.valueOf(obj));
		return result;
	}
}
