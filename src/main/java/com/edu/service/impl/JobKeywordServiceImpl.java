package com.edu.service.impl;

import com.edu.service.JobKeywordService;
import com.edu.vo.JobFilterResultVO;
import com.edu.vo.JobKeywordVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class JobKeywordServiceImpl implements JobKeywordService {
    private static final int MAX_KEYWORDS = 18;

    private final KeywordCatalog catalog;

    public JobKeywordServiceImpl(ObjectMapper objectMapper) {
        this.catalog = loadCatalog(objectMapper);
    }

    @Override
    public List<JobKeywordVO> analyze(List<JobFilterResultVO.JobSummary> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            return List.of();
        }
        Map<String, KeywordScore> scores = new HashMap<>();
        for (JobFilterResultVO.JobSummary job : jobs) {
            collect(job == null ? null : job.getJobName(), 2.0, scores);
            collect(job == null ? null : job.getJobDesc(), 1.0, scores);
        }
        double maxWeight = scores.values().stream()
                .mapToDouble(KeywordScore::weight)
                .max()
                .orElse(1.0);
        return scores.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, KeywordScore>>comparingDouble(entry -> entry.getValue().weight()).reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(MAX_KEYWORDS)
                .map(entry -> new JobKeywordVO(entry.getKey(), entry.getValue().count(), entry.getValue().weight(),
                        Math.max(8, (int) Math.round(entry.getValue().weight() * 100 / maxWeight))))
                .toList();
    }

    @Override
    public Set<String> extractKeywords(String text) {
        Map<String, KeywordScore> scores = new HashMap<>();
        collect(text, 1.0, scores);
        return new LinkedHashSet<>(scores.keySet());
    }

    private void collect(String text, double baseWeight, Map<String, KeywordScore> scores) {
        if (text == null || text.isBlank()) {
            return;
        }
        String lowerText = text.toLowerCase(Locale.ROOT);
        for (String stopWord : catalog.stopWords()) {
            lowerText = lowerText.replace(stopWord.toLowerCase(Locale.ROOT), " ");
        }
        Set<String> hitInText = new HashSet<>();
        for (Map.Entry<String, String> entry : catalog.aliasToSkill().entrySet()) {
            String alias = entry.getKey();
            if (!alias.isBlank() && lowerText.contains(alias.toLowerCase(Locale.ROOT))) {
                hitInText.add(entry.getValue());
            }
        }
        for (String skill : hitInText) {
            KeywordScore current = scores.getOrDefault(skill, new KeywordScore(0, 0));
            scores.put(skill, new KeywordScore(current.count() + 1, current.weight() + baseWeight));
        }
    }

    private KeywordCatalog loadCatalog(ObjectMapper objectMapper) {
        try (InputStream stream = new ClassPathResource("resume-match/skill-keywords.json").getInputStream()) {
            RawCatalog raw = objectMapper.readValue(stream, new TypeReference<RawCatalog>() {});
            Map<String, String> aliasToSkill = new HashMap<>();
            for (String skill : nullToEmpty(raw.skills())) {
                aliasToSkill.put(skill, skill);
            }
            for (Map.Entry<String, String> entry : nullToEmpty(raw.synonyms()).entrySet()) {
                String canonical = entry.getValue();
                if (canonical != null && !canonical.isBlank()) {
                    aliasToSkill.put(entry.getKey(), canonical);
                }
            }
            return new KeywordCatalog(aliasToSkill, nullToEmpty(raw.stopWords()));
        } catch (IOException ex) {
            throw new IllegalStateException("关键词配置加载失败", ex);
        }
    }

    private List<String> nullToEmpty(List<String> values) {
        return values == null ? List.of() : values;
    }

    private Map<String, String> nullToEmpty(Map<String, String> values) {
        return values == null ? Map.of() : values;
    }

    private record RawCatalog(List<String> skills, Map<String, String> synonyms, List<String> stopWords) {
    }

    private record KeywordCatalog(Map<String, String> aliasToSkill, List<String> stopWords) {
    }

    private record KeywordScore(int count, double weight) {
    }
}
