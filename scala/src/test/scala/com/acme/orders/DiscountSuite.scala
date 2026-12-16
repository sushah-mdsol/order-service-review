package com.acme.orders

class DiscountSuite extends munit.FunSuite:

  test("parses percentage and fixed codes") {
    assertEquals(Discount.parse("PCT-15"), Discount(15, 0))
    assertEquals(Discount.parse("FIX-500"), Discount(0, 500))
  }

  test("no discounts combine to nothing") {
    assertEquals(Monoid.combineAll(List.empty[Discount]), Discount.None)
  }

  test("fixed discounts add up") {
    assertEquals(Monoid.combineAll(List(Discount(0, 200), Discount(0, 300))), Discount(0, 500))
  }
