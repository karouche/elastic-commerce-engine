package com.elasticcommerceengine.synonym.adapters.in.web;

import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * {@code language} is optional and defaults to {@code en}; it accepts {@code en} or {@code fr}.
 */
public record SynonymRuleRequest(
        @Schema(description = "Term to match", example = "sofa", requiredMode = Schema.RequiredMode.REQUIRED)
        String term,
        @ArraySchema(schema = @Schema(description = "Equivalent term; must not contain commas or line breaks",
                example = "couch"), minItems = 1, arraySchema = @Schema(description = "Equivalent search terms",
                requiredMode = Schema.RequiredMode.REQUIRED))
        List<String> synonyms,
        @Schema(description = "Language code; defaults to en", allowableValues = {"en", "fr"}, example = "fr")
        String language
) {

    SynonymRule toDomain(SynonymRuleId id) {
        return new SynonymRule(id, term, synonyms, Language.fromCode(language));
    }
}
