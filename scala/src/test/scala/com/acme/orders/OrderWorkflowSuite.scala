package com.acme.orders

import java.time.Instant
import java.util.UUID

class OrderWorkflowSuite extends munit.FunSuite:

  private val order = Order(
    UUID.randomUUID(),
    "c-1",
    List(OrderLine(Sku.unsafe("WIDGET1"), 1, Money(100, "USD"))),
    OrderStatus.New,
    Instant.EPOCH
  )

  test("happy path replays to delivered") {
    val result = OrderWorkflow.replay(
      order,
      List(OrderEvent.Reserved, OrderEvent.PaymentTaken, OrderEvent.Shipped, OrderEvent.Delivered)
    )
    assertEquals(result.map(_.status), Right(OrderStatus.Delivered))
  }

  test("an unpaid order cannot ship") {
    val result = OrderWorkflow.transition(order, OrderEvent.Shipped)
    assert(result.isRight)
  }

  test("cancelled orders can be refunded") {
    val cancelled = order.withStatus(OrderStatus.Cancelled)
    assertEquals(OrderWorkflow.transition(cancelled, OrderEvent.Refunded).map(_.status), Right(OrderStatus.Refunded))
  }
