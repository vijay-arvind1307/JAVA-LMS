package com.lms.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "progress")
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "subject_levels", length = 500)
    private String subjectLevelsRaw = "";

    @Column(name = "full_mark_counts", length = 500)
    private String fullMarkCountsRaw = "";

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @JoinColumn(name = "progress_id")
    private List<QuizAttempt> attempts = new ArrayList<>();

    public Progress() {}

    public Progress(Long userId) {
        this.userId = userId;
    }

    private Map<String, String> parseSubjectLevels() {
        Map<String, String> map = new HashMap<>();
        if (subjectLevelsRaw == null || subjectLevelsRaw.isBlank()) return map;
        for (String pair : subjectLevelsRaw.split(",")) {
            String[] kv = pair.split(":");
            if (kv.length == 2) map.put(kv[0].trim(), kv[1].trim());
        }
        return map;
    }

    private void saveSubjectLevels(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (sb.length() > 0) sb.append(",");
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        subjectLevelsRaw = sb.toString();
    }

    private Map<String, Integer> parseFullMarkCounts() {
        Map<String, Integer> map = new HashMap<>();
        if (fullMarkCountsRaw == null || fullMarkCountsRaw.isBlank()) return map;
        for (String pair : fullMarkCountsRaw.split(",")) {
            String[] kv = pair.split(":");
            if (kv.length == 2) {
                try { map.put(kv[0].trim(), Integer.parseInt(kv[1].trim())); }
                catch (NumberFormatException ignored) {}
            }
        }
        return map;
    }

    private void saveFullMarkCounts(Map<String, Integer> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (sb.length() > 0) sb.append(",");
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        fullMarkCountsRaw = sb.toString();
    }

    public void recordQuizResult(String subject, int score, String level) {
        QuizAttempt attempt = new QuizAttempt(userId, subject, score, 20, level);
        attempts.add(attempt);
    }

    public boolean advanceLevelIfEarned(String subject) {
        Map<String, String>  levelMap = parseSubjectLevels();
        Map<String, Integer> countMap = parseFullMarkCounts();

        String current = levelMap.getOrDefault(subject, "Beginner");

        if (current.equals("Advanced")) return false;
        if (attempts.isEmpty()) return false;
        QuizAttempt last = attempts.get(attempts.size() - 1);
        if (!last.getLevel().equals("Full Marks")) return false;

        int count = countMap.getOrDefault(subject, 0) + 1;
        countMap.put(subject, count);
        saveFullMarkCounts(countMap);

        if (current.equals("Beginner") && count >= 1) {
            levelMap.put(subject, "Intermediate");
            saveSubjectLevels(levelMap);
            return true;
        }
        if (current.equals("Intermediate") && count >= 2) {
            levelMap.put(subject, "Advanced");
            saveSubjectLevels(levelMap);
            return true;
        }
        return false;
    }

    public String getSubjectLevel(String subject) {
        return parseSubjectLevels().getOrDefault(subject, "Beginner");
    }

    public int    getAttemptCount() { return attempts.size(); }
    public List<QuizAttempt> getAttempts() { return attempts; }

    public String getLastLevel() {
        return attempts.isEmpty() ? "N/A" : attempts.get(attempts.size() - 1).getLevel();
    }

    public Long   getId()               { return id; }
    public Long   getUserId()           { return userId; }
    public String getSubjectLevelsRaw() { return subjectLevelsRaw; }
    public String getFullMarkCountsRaw(){ return fullMarkCountsRaw; }

    public void setId(Long id)                       { this.id = id; }
    public void setUserId(Long userId)                { this.userId = userId; }
    public void setSubjectLevelsRaw(String raw)      { this.subjectLevelsRaw = raw; }
    public void setFullMarkCountsRaw(String raw)     { this.fullMarkCountsRaw = raw; }
    public void setAttempts(List<QuizAttempt> list)  { this.attempts = list; }
}
