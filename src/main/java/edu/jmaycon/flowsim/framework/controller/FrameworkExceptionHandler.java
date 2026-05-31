package edu.jmaycon.flowsim.framework.controller;

import edu.jmaycon.flowsim.framework.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FrameworkExceptionHandler {

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ErrorResponse handleGenericException(Exception ex) {
		return ErrorResponse.builder().message(ex.getMessage()).errorCode("SYSTEM_ERROR")
				.timestamp(System.currentTimeMillis()).build();
	}
}
