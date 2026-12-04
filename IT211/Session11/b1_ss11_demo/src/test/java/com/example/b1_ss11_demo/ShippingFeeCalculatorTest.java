package com.example.b1_ss11_demo;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class ShippingFeeCalculatorTest {

    private final ShippingFeeCalculator calculator = new ShippingFeeCalculator();

    @Test
    void shouldCalculateFeeForWeightLessThanOrEqualOneAndDistanceLessThanTen() {

        double fee = calculator.calculateFee(1, 5);

        assertThat(fee).isEqualTo(50000);
    }

    @Test
    void shouldCalculateFeeForIntegerWeightAndDistanceBetween10And50() {

        double fee = calculator.calculateFee(3, 20);

        assertThat(fee).isEqualTo(170000);
    }

    @Test
    void shouldCalculateFeeForDecimalWeightAndDistanceGreaterThan50() {

        double fee = calculator.calculateFee(2.3, 60);

        assertThat(fee).isEqualTo(359000);
    }

    @Test
    void shouldCalculateFeeAtBoundary10Km() {

        double fee = calculator.calculateFee(1, 10);

        assertThat(fee).isEqualTo(100000);
    }

    @Test
    void shouldCalculateFeeAtBoundary50Km() {

        double fee = calculator.calculateFee(1, 50);

        assertThat(fee).isEqualTo(299000);
    }

    @Test
    void shouldThrowExceptionWhenWeightInvalid() {

        assertThatThrownBy(() ->
                calculator.calculateFee(0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }

    @Test
    void shouldThrowExceptionWhenDistanceInvalid() {

        assertThatThrownBy(() ->
                calculator.calculateFee(1, -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }
}