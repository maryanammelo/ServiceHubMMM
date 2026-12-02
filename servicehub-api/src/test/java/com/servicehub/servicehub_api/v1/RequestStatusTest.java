package com.servicehub.servicehub_api.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class RequestStatusTest {
 static Stream<Arguments> transitions() {
  return Stream.of(RequestStatus.values()).flatMap(from->Stream.of(RequestStatus.values()).map(to->Arguments.of(from,to)));
 }
 @ParameterizedTest(name="RN08: {0} → {1}") @MethodSource("transitions")
 void rn08TodasAs25Combinacoes(RequestStatus from,RequestStatus to) {
  boolean expected=(from==RequestStatus.PENDING && (to==RequestStatus.ACCEPTED||to==RequestStatus.CANCELLED))
    ||(from==RequestStatus.ACCEPTED && (to==RequestStatus.IN_PROGRESS||to==RequestStatus.CANCELLED))
    ||(from==RequestStatus.IN_PROGRESS && to==RequestStatus.COMPLETED);
  assertEquals(expected,from.canTransitionTo(to));
 }
}
