package com.elasticcommerceengine.queryrule.adapters.in.web;

import com.elasticcommerceengine.queryrule.application.port.in.CreateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.DeleteQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.GetQueryRulesUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.UpdateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/query-rules")
@Tag(name = "Query rules", description = "Manage search query rules that boost, pin or hide products")
class QueryRuleController {

    private final CreateQueryRuleUseCase createQueryRule;
    private final UpdateQueryRuleUseCase updateQueryRule;
    private final DeleteQueryRuleUseCase deleteQueryRule;
    private final GetQueryRulesUseCase getQueryRules;

    QueryRuleController(CreateQueryRuleUseCase createQueryRule,
                        UpdateQueryRuleUseCase updateQueryRule,
                        DeleteQueryRuleUseCase deleteQueryRule,
                        GetQueryRulesUseCase getQueryRules) {
        this.createQueryRule = createQueryRule;
        this.updateQueryRule = updateQueryRule;
        this.deleteQueryRule = deleteQueryRule;
        this.getQueryRules = getQueryRules;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a query rule")
    QueryRuleResponse create(@RequestBody QueryRuleRequest request) {
        var id = new QueryRuleId(UUID.randomUUID().toString());
        return QueryRuleResponse.from(createQueryRule.execute(request.toDomain(id)));
    }

    @GetMapping
    @Operation(summary = "List all query rules")
    List<QueryRuleResponse> list() {
        return getQueryRules.execute().stream().map(QueryRuleResponse::from).toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a query rule")
    QueryRuleResponse update(@PathVariable String id, @RequestBody QueryRuleRequest request) {
        return QueryRuleResponse.from(updateQueryRule.execute(request.toDomain(new QueryRuleId(id))));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a query rule")
    void delete(@PathVariable String id) {
        deleteQueryRule.execute(new QueryRuleId(id));
    }
}
