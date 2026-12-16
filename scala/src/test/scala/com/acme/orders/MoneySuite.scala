package com.acme.orders

class MoneySuite extends munit.FunSuite:

  test("adds amounts in the same currency") {
    assertEquals(Money(100, "USD") + Money(250, "USD"), Money(350, "USD"))
  }

  test("rejects mixed currencies") {
    intercept[IllegalArgumentException](Money(100, "USD") + Money(100, "EUR"))
  }

  test("rejects negative amounts") {
    intercept[IllegalArgumentException](Money(-1, "USD"))
  }

  test("multiplication overflow is detected") {
    intercept[ArithmeticException](Money(Long.MaxValue, "USD") * 2)
  }
