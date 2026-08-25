package com.Kernova.ERP.service.performance;

import com.Kernova.ERP.domain.model.PerformanceEvaluation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PerformanceScoreCalculatorTest {

    private PerformanceEvaluation evaluation(Long criterionId, Integer score, Double weight) {
        PerformanceEvaluation evaluation = new PerformanceEvaluation(null, criterionId, score, null);
        evaluation.setCriterionWeight(weight);
        return evaluation;
    }

    @Test
    void testCalculate_WeightedAverage() {
        // (80*2 + 60*1) / (2+1) = 220/3 = 73.33
        double result = PerformanceScoreCalculator.calculate(List.of(
                evaluation(1L, 80, 2.0),
                evaluation(2L, 60, 1.0)
        ));
        assertEquals(73.33, result, 0.001);
    }

    @Test
    void testCalculate_AllEqualWeights_SimpleAverage() {
        double result = PerformanceScoreCalculator.calculate(List.of(
                evaluation(1L, 50, 1.0),
                evaluation(2L, 100, 1.0)
        ));
        assertEquals(75.0, result, 0.001);
    }

    @Test
    void testCalculate_EmptyEvaluations_ReturnsZero() {
        assertEquals(0d, PerformanceScoreCalculator.calculate(List.of()));
        assertEquals(0d, PerformanceScoreCalculator.calculate(null));
    }

    @Test
    void testCalculate_NullWeight_TreatedAsOne() {
        double result = PerformanceScoreCalculator.calculate(List.of(
                evaluation(1L, 70, null),
                evaluation(2L, 90, 1.0)
        ));
        assertEquals(80.0, result, 0.001);
    }

    @Test
    void testCalculate_RoundingToTwoDecimals() {
        // (10 * 3) / 3 = 3.333... -> 3.33
        double result = PerformanceScoreCalculator.calculate(List.of(
                evaluation(1L, 10, 1.0),
                evaluation(2L, 10, 1.0),
                evaluation(3L, 10, 1.0)
        ));
        assertEquals(10.0, result, 0.0001);
        // Non-trivial rounding: (85*1 + 66*3) / 4 = 70.75
        double rounded = PerformanceScoreCalculator.calculate(List.of(
                evaluation(1L, 85, 1.0),
                evaluation(2L, 66, 3.0)
        ));
        assertEquals(70.75, rounded, 0.0001);
    }

    @Test
    void testValidateScore_AcceptsBoundaryValues() {
        assertDoesNotThrow(() -> PerformanceScoreCalculator.validateScore(0, "Productivity"));
        assertDoesNotThrow(() -> PerformanceScoreCalculator.validateScore(100, "Productivity"));
    }

    @Test
    void testValidateScore_RejectsOutOfRange() {
        IllegalArgumentException below = assertThrows(IllegalArgumentException.class,
                () -> PerformanceScoreCalculator.validateScore(-1, "Teamwork"));
        assertTrue(below.getMessage().contains("Teamwork"));

        IllegalArgumentException above = assertThrows(IllegalArgumentException.class,
                () -> PerformanceScoreCalculator.validateScore(101, "Teamwork"));
        assertTrue(above.getMessage().contains("between"));
    }
}
