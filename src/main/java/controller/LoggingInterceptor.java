package controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoggingInterceptor implements HandlerInterceptor {

  private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);
  private static final String START_TIME = "startTime";

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    request.setAttribute(START_TIME, System.currentTimeMillis());
    log.info("→ {} {}", request.getMethod(), request.getRequestURI());
    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    long duration = System.currentTimeMillis() - (long) request.getAttribute(START_TIME);
    if (ex == null) {
      log.info(
          "← {} {} {}ms status={}",
          request.getMethod(),
          request.getRequestURI(),
          duration,
          response.getStatus());
    } else {
      log.error(
          "← {} {} {}ms status={} error={}",
          request.getMethod(),
          request.getRequestURI(),
          duration,
          response.getStatus(),
          ex.getMessage());
    }
  }
}
