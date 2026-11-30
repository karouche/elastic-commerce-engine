package com.elasticcommerceengine.synonym.adapters.in.web;

import com.elasticcommerceengine.synonym.application.port.in.CreateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.in.DeleteSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.in.GetSynonymRulesUseCase;
import com.elasticcommerceengine.synonym.application.port.in.UpdateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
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
@RequestMapping("/synonyms")
@Tag(name = "Synonyms", description = "Manage search synonym rules")
class SynonymController {

    private final CreateSynonymRuleUseCase createSynonymRule;
    private final UpdateSynonymRuleUseCase updateSynonymRule;
    private final DeleteSynonymRuleUseCase deleteSynonymRule;
    private final GetSynonymRulesUseCase getSynonymRules;

    SynonymController(CreateSynonymRuleUseCase createSynonymRule,
                      UpdateSynonymRuleUseCase updateSynonymRule,
                      DeleteSynonymRuleUseCase deleteSynonymRule,
                      GetSynonymRulesUseCase getSynonymRules) {
        this.createSynonymRule = createSynonymRule;
        this.updateSynonymRule = updateSynonymRule;
        this.deleteSynonymRule = deleteSynonymRule;
        this.getSynonymRules = getSynonymRules;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a synonym rule")
    SynonymRuleResponse create(@RequestBody SynonymRuleRequest request) {
        var id = new SynonymRuleId(UUID.randomUUID().toString());
        return SynonymRuleResponse.from(createSynonymRule.execute(request.toDomain(id)));
    }

    @GetMapping
    @Operation(summary = "List all synonym rules")
    List<SynonymRuleResponse> list() {
        return getSynonymRules.execute().stream().map(SynonymRuleResponse::from).toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a synonym rule")
    SynonymRuleResponse update(@PathVariable String id, @RequestBody SynonymRuleRequest request) {
        return SynonymRuleResponse.from(updateSynonymRule.execute(request.toDomain(new SynonymRuleId(id))));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a synonym rule")
    void delete(@PathVariable String id) {
        deleteSynonymRule.execute(new SynonymRuleId(id));
    }
}
