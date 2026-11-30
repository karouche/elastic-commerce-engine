package com.elasticcommerceengine.common.adapters.in.web;

import com.elasticcommerceengine.common.domain.DomainException;
import java.util.Locale;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

/**
 * Builds RFC 9457 problem details whose title and detail are localized to the request locale.
 */
@Component
public class LocalizedProblemFactory {

    private final MessageSource messageSource;

    public LocalizedProblemFactory(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public ProblemDetail problem(HttpStatus status, String titleKey, DomainException exception) {
        Locale locale = LocaleContextHolder.getLocale();
        String detail = messageSource.getMessage(
                exception.messageKey(), exception.arguments(), exception.messageKey(), locale);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(messageSource.getMessage(titleKey, null, titleKey, locale));
        return problem;
    }
}
