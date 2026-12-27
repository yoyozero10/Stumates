package com.aistudyloop.backend.domain;

import java.util.List;

/** One topic per day, written before the details so that a roadmap generated in chunks stays coherent. */
public record PlanOutline(List<Topic> topics) {
    public record Topic(int day, String topic) {}

    public PlanOutline { topics = List.copyOf(topics); }

    /** Requires exactly {@code days} topics numbered from 1. */
    public void requireDays(int days) {
        if (topics.size() != days) throw new InvalidStudyResponseException();
        for (int i = 0; i < days; i++) {
            if (topics.get(i).day() != i + 1 || topics.get(i).topic().isBlank()) throw new InvalidStudyResponseException();
        }
    }

    /** Requires between 1 and {@code maxDays} topics numbered consecutively from 1. */
    public void requireDaysUpTo(int maxDays) {
        if (topics.isEmpty() || topics.size() > maxDays) throw new InvalidStudyResponseException();
        requireDays(topics.size());
    }
}
