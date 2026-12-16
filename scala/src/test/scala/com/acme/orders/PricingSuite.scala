package com.acme.orders

class PricingSuite extends munit.FunSuite:

  private val widget = Sku.unsafe("WIDGET1")
  private val lines = List(OrderLine(widget, 2, Money(1000, "USD")), OrderLine(widget, 1, Money(500, "USD")))

  test("subtotal sums the lines") {
    assertEquals(Pricing.subtotal(lines), Money(2500, "USD"))
  }

  test("tax rounds half up") {
    assertEquals(Pricing.tax(Money(1000, "USD")), Money(83, "USD"))
  }

  test("total without discounts adds tax") {
    assertEquals(Pricing.total(lines, Nil), Money(2706, "USD"))
  }

  test("fixed discount comes off before tax") {
    assertEquals(Pricing.total(lines, List(Discount(0, 500))), Money(2165, "USD"))
  }
