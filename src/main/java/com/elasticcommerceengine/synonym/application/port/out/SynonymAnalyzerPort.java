package com.elasticcommerceengine.synonym.application.port.out;

/**
 * Makes the latest synonym file visible to the search analyzers that use it.
 */
public interface SynonymAnalyzerPort {

    void reload();
}
