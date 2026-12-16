package com.acme.orders

class SkuSuite extends munit.FunSuite:

  test("accepts upper-case alphanumerics") {
    assert(Sku.from("WIDGET1").isRight)
  }

  test("rejects lower case, short and null values") {
    assert(Sku.from("widget").isLeft)
    assert(Sku.from("AB").isLeft)
    assert(Sku.from(null).isLeft)
  }
