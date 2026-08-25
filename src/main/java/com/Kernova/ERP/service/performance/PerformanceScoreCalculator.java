package com.Kernova.ERP.service.performance;

import com.Kernova.ERP.domain.model.PerformanceEvaluation;

import java.util.List;
import java.util.Objects;

public final class PerformanceScoreCalculator {

    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 100;

    private PerformanceScoreCalculator() {
    }

    /**
     * Weighted overall score on a 0-100 scale:
     *   overallScore = SUM(score * weight) / SUM(weights)
     */
    public static double calculate(List<PerformanceEvaluation> evaluations) {
        if (evaluations == null || evaluations.isEmpty()) {
            return 0d;
        }
        double weightedSum = 0d;
        double totalWeight = 0d;
        for (PerformanceEvaluation evaluation : evaluations) {
            if (evaluation == null || evaluation.getScore() == null) {
                continue;
            }
            double weight = evaluation.getCriterionWeight() != null ? evaluation.getCriterionWeight() : 1d;
            weightedSum += evaluation.getScore() * weight;
            totalWeight += weight;
        }
        if (totalWeight <= 0d) {
            return 0d;
        }
        return round2(weightedSum / totalWeight);
    }

    public static void validateScore(Integer score, String criterionName) {
        Objects.requireNonNull(score, "Score cannot be null");
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    "Score for criterion '" + criterionName + "' must be between " + MIN_SCORE + " and " + MAX_SCORE);
        }
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
