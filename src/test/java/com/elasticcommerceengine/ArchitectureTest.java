package com.elasticcommerceengine;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.elasticcommerceengine")
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainDoesNotDependOnFrameworksOrElasticsearch = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "co.elastic..", "io.micrometer..",
                    "com.fasterxml..", "tools.jackson..", "io.swagger..");

    @ArchTest
    static final ArchRule applicationDoesNotDependOnAdapters = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAPackage("..adapters..");

    @ArchTest
    static final ArchRule inboundAdaptersDoNotDependOnOutboundAdapters = noClasses()
            .that().resideInAPackage("..adapters.in..")
            .should().dependOnClassesThat().resideInAPackage("..adapters.out..");

    @ArchTest
    static final ArchRule elasticsearchIsOnlyUsedByOutboundAdapters = noClasses()
            .that().resideOutsideOfPackage("..adapters.out.elasticsearch..")
            .and().resideOutsideOfPackage("..configuration..")
            .should().dependOnClassesThat().resideInAPackage("co.elastic..");
}
