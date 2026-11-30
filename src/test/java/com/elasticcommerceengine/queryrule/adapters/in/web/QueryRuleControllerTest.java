package com.elasticcommerceengine.queryrule.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.elasticcommerceengine.common.adapters.in.web.LocalizedProblemFactory;
import com.elasticcommerceengine.queryrule.application.port.in.CreateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.DeleteQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.GetQueryRulesUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.UpdateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.search.domain.ProductId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(QueryRuleController.class)
@Import(LocalizedProblemFactory.class)
class QueryRuleControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean CreateQueryRuleUseCase createRule;
    @MockitoBean UpdateQueryRuleUseCase updateRule;
    @MockitoBean DeleteQueryRuleUseCase deleteRule;
    @MockitoBean GetQueryRulesUseCase getRules;

    @Test
    void createsBoostRuleAndNormalizesQuery() throws Exception {
        when(createRule.execute(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(post("/query-rules").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\" Shoes \",\"type\":\"boost\",\"productId\":\"p1\",\"boost\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.query").value("shoes"))
                .andExpect(jsonPath("$.type").value("boost"))
                .andExpect(jsonPath("$.productId").value("p1"))
                .andExpect(jsonPath("$.boost").value(2));
    }

    @Test
    void listsUpdatesAndDeletesRules() throws Exception {
        QueryRule rule = new QueryRule(new QueryRuleId("r1"), "shoes", new HideProduct(new ProductId("p1")));
        when(getRules.execute()).thenReturn(List.of(rule));
        when(updateRule.execute(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(get("/query-rules")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("hide"));
        mvc.perform(put("/query-rules/r1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"shoes\",\"type\":\"pin\",\"productId\":\"p2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("r1"))
                .andExpect(jsonPath("$.type").value("pin"))
                .andExpect(jsonPath("$.productId").value("p2"));
        mvc.perform(delete("/query-rules/r1")).andExpect(status().isNoContent());
        verify(deleteRule).execute(new QueryRuleId("r1"));
    }

    @Test
    void rejectsUnsupportedTypeAndMissingBoost() throws Exception {
        mvc.perform(post("/query-rules").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"shoes\",\"type\":\"unknown\",\"productId\":\"p1\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/query-rules").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"shoes\",\"type\":\"boost\",\"productId\":\"p1\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(createRule);
    }
}
