package com.elasticcommerceengine.synonym.adapters.out.file;

import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.synonym.application.port.out.SynonymRulePort;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores synonym rules in one Solr-format file per language inside a directory, for example
 * {@code synonyms-en.txt} and {@code synonyms-fr.txt}. Elasticsearch's {@code synonym_graph} token filters read
 * these files. Each rule is written as a {@code term, synonym, ...} line preceded by an {@code # id:} comment
 * that keeps its identity across rewrites. Writes go to a temporary file that then replaces the original atomically.
 */
public final class FileSynonymRuleAdapter implements SynonymRulePort {

    private static final String ID_PREFIX = "# id:";
    private static final String SEPARATOR = ", ";

    private final Path directory;

    public FileSynonymRuleAdapter(Path directory) {
        this.directory = directory;
    }

    /**
     * File name holding the rules of one language, shared with the Elasticsearch analyzer configuration.
     */
    public static String fileName(Language language) {
        return "synonyms-" + language.code() + ".txt";
    }

    @Override
    public synchronized SynonymRule save(SynonymRule rule) {
        for (Language other : Language.values()) {
            if (other != rule.language()) {
                removeFrom(other, rule.id());
            }
        }
        List<SynonymRule> rules = new ArrayList<>(readAll(rule.language()));
        int index = indexOf(rules, rule.id());
        if (index >= 0) {
            rules.set(index, rule);
        } else {
            rules.add(rule);
        }
        writeAll(rule.language(), rules);
        return rule;
    }

    @Override
    public synchronized Optional<SynonymRule> findById(SynonymRuleId id) {
        return findAll().stream().filter(rule -> rule.id().equals(id)).findFirst();
    }

    @Override
    public synchronized List<SynonymRule> findAll() {
        List<SynonymRule> all = new ArrayList<>();
        for (Language language : Language.values()) {
            all.addAll(readAll(language));
        }
        return all;
    }

    @Override
    public synchronized void delete(SynonymRuleId id) {
        for (Language language : Language.values()) {
            removeFrom(language, id);
        }
    }

    private void removeFrom(Language language, SynonymRuleId id) {
        List<SynonymRule> rules = readAll(language);
        if (rules.stream().anyMatch(rule -> rule.id().equals(id))) {
            List<SynonymRule> remaining = new ArrayList<>(rules);
            remaining.removeIf(rule -> rule.id().equals(id));
            writeAll(language, remaining);
        }
    }

    private List<SynonymRule> readAll(Language language) {
        Path file = directory.resolve(fileName(language));
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<SynonymRule> rules = new ArrayList<>();
            String pendingId = null;
            for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String line = raw.strip();
                if (line.startsWith(ID_PREFIX)) {
                    pendingId = line.substring(ID_PREFIX.length()).strip();
                } else if (!line.isEmpty() && !line.startsWith("#")) {
                    List<String> values = Arrays.stream(line.split(","))
                            .map(String::strip)
                            .toList();

                    String id = pendingId != null
                            ? pendingId
                            : UUID.nameUUIDFromBytes(line.getBytes(StandardCharsets.UTF_8)).toString();

                    rules.add(new SynonymRule(
                            new SynonymRuleId(id),
                            values.getFirst(),
                            values.subList(1, values.size()),
                            language));

                    pendingId = null;
                }
            }
            return rules;
        } catch (IOException e) {
            throw new IllegalStateException("Reading synonym file failed: " + file, e);
        }
    }

    private void writeAll(Language language, List<SynonymRule> rules) {
        List<String> lines = new ArrayList<>();
        for (SynonymRule rule : rules) {
            lines.add(ID_PREFIX + rule.id().value());
            List<String> values = new ArrayList<>();
            values.add(rule.term());
            values.addAll(rule.synonyms());
            lines.add(String.join(SEPARATOR, values));
        }
        Path file = directory.resolve(fileName(language));
        Path temporary = null;
        try {
            Files.createDirectories(directory);
            temporary = Files.createTempFile(directory, "synonyms", ".tmp");
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(
                    temporary,
                    file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Best effort cleanup
                }
            }
            throw new IllegalStateException("Writing synonym file failed: " + file, e);
        }
    }

    private static int indexOf(List<SynonymRule> rules, SynonymRuleId id) {
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
