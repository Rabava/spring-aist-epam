package com.codekitchen.controller.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.codekitchen.exception.ResourceNotFoundException;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;

@Controller
@ControllerAdvice
public class GlobalExceptionHandler implements ErrorController {
    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @RequestMapping("/error")
    public ModelAndView handleServletError(HttpServletRequest request) {

        Object statusAttribute =
                request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        int statusCode = statusAttribute instanceof Integer
                ? (Integer) statusAttribute
                : HttpStatus.INTERNAL_SERVER_ERROR.value();

        HttpStatus status = HttpStatus.resolve(statusCode);

        if (status == null || !status.isError()) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return createErrorPage(status);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException exception) {

        log.debug("Resource not found: {}", exception.getMessage());

        return createErrorPage(HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException exception) {

        log.warn("Access denied: {}", exception.getMessage());

        return createErrorPage(HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpectedException(Exception exception) {

        log.error("Unexpected application error", exception);

        return createErrorPage(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ModelAndView createErrorPage(HttpStatus status) {

        String viewName;

        switch (status) {
            case NOT_FOUND:
                viewName = "public/error/not-found-error-page";
                break;

            case FORBIDDEN:
                viewName = "public/error/forbidden-error-page";
                break;

            default:
                viewName = "public/error/common-error-page";
                break;
        }

        ModelAndView modelAndView = new ModelAndView(viewName);
        modelAndView.setStatus(status);

        return modelAndView;
    }
}