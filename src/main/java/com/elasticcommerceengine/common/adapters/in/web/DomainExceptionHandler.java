package com.elasticcommerceengine.common.adapters.in.web;

import com.elasticcommerceengine.common.domain.DomainException;
import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class DomainExceptionHandler {

    private final LocalizedProblemFactory problems;

    DomainExceptionHandler(LocalizedProblemFactory problems) {
        this.problems = problems;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        return problems.problem(HttpStatus.NOT_FOUND, "problem.title.notFound", exception);
    }

    @ExceptionHandler(DomainException.class)
    ProblemDetail handleInvalidRequest(DomainException exception) {
        return problems.problem(HttpStatus.BAD_REQUEST, "problem.title.badRequest", exception);
    }
}
