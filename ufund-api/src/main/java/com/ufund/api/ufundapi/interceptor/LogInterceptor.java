package com.ufund.api.ufundapi.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * The {@code LogInterceptor} logs information of data handling in the API.
 * <p>
 * This class writes {@code logger} information on the HTTP Responses and Requests
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 1.1
 * @since 1.0
 */
@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(LogInterceptor.class);
    //Logs the http request before reaching the controller
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        logger.info("Request: Method = {}, URI = {}", request.getMethod(), request.getRequestURI());
        return true;
    }

    //Logs the http response after service is done
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        logger.info("Response: Status = {}", response.getStatus());
    }

}
