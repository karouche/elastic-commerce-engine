package com.elasticcommerceengine.search.adapters.in.web;

import com.elasticcommerceengine.common.adapters.in.web.LocalizedProblemFactory;
import com.elasticcommerceengine.search.domain.InvalidSearchQueryException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = SearchController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class SearchExceptionHandler {

    private final LocalizedProblemFactory problems;

    SearchExceptionHandler(LocalizedProblemFactory problems) {
        this.problems = problems;
    }

    @ExceptionHandler(InvalidSearchQueryException.class)
    ProblemDetail handleInvalidQuery(InvalidSearchQueryException ex) {
        return problems.problem(HttpStatus.BAD_REQUEST, "problem.title.invalidSearchQuery", ex);
    }
}
