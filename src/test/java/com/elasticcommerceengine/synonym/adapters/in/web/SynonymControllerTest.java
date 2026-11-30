package com.elasticcommerceengine.synonym.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.elasticcommerceengine.common.adapters.in.web.LocalizedProblemFactory;
import com.elasticcommerceengine.synonym.application.port.in.CreateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.in.DeleteSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.in.GetSynonymRulesUseCase;
import com.elasticcommerceengine.synonym.application.port.in.UpdateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SynonymController.class)
@Import(LocalizedProblemFactory.class)
class SynonymControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean CreateSynonymRuleUseCase createRule;
    @MockitoBean UpdateSynonymRuleUseCase updateRule;
    @MockitoBean DeleteSynonymRuleUseCase deleteRule;
    @MockitoBean GetSynonymRulesUseCase getRules;

    @Test
    void createsFrenchAndDefaultsToEnglish() throws Exception {
        when(createRule.execute(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(post("/synonyms").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"term\":\"canape\",\"synonyms\":[\"sofa\"],\"language\":\"fr\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.language").value("fr"))
                .andExpect(jsonPath("$.synonyms[0]").value("sofa"));
        mvc.perform(post("/synonyms").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"term\":\"sofa\",\"synonyms\":[\"couch\"]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.language").value("en"));
    }

    @Test
    void listsUpdatesAndDeletesRules() throws Exception {
        when(getRules.execute()).thenReturn(List.of(new SynonymRule(new SynonymRuleId("s1"), "sofa", List.of("couch"))));
        when(updateRule.execute(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(get("/synonyms")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value("s1"));
        mvc.perform(put("/synonyms/s1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"term\":\"canape\",\"synonyms\":[\"sofa\"],\"language\":\"fr\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.language").value("fr"));
        mvc.perform(delete("/synonyms/s1")).andExpect(status().isNoContent());
        verify(deleteRule).execute(new SynonymRuleId("s1"));
    }

    @Test
    void rejectsUnsupportedLanguageWithoutCreatingRule() throws Exception {
        mvc.perform(post("/synonyms").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"term\":\"sofa\",\"synonyms\":[\"couch\"],\"language\":\"de\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(createRule);
    }
}
