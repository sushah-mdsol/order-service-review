package com.acme.orders

import java.time.Instant
import java.util.UUID

class OrderSuite extends munit.FunSuite:

  private val line = OrderLine(Sku.unsafe("WIDGET1"), 2, Money(500, "USD"))

  test("line total multiplies by quantity") {
    assertEquals(line.total, Money(1000, "USD"))
  }

  test("an order needs at least one line") {
    intercept[IllegalArgumentException](Order(UUID.randomUUID(), "c-1", Nil, OrderStatus.New, Instant.EPOCH))
  }

  test("withStatus keeps everything else") {
    val order = Order(UUID.randomUUID(), "c-1", List(line), OrderStatus.New, Instant.EPOCH)
    val paid = order.withStatus(OrderStatus.Paid)
    assertEquals(paid.id, order.id)
    assertEquals(paid.status, OrderStatus.Paid)
  }
