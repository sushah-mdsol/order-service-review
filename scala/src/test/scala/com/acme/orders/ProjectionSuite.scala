package com.acme.orders

import java.util.UUID

class ProjectionSuite extends munit.FunSuite:

  private val first = UUID.randomUUID()
  private val second = UUID.randomUUID()

  private val events = List(
    StoredEvent(first, OrderEvent.PaymentTaken, Some(Money(1000, "USD")), "alice"),
    StoredEvent(second, OrderEvent.PaymentTaken, Some(Money(2500, "USD")), "bob"),
    StoredEvent(second, OrderEvent.Shipped, None, "bob")
  )

  test("sums revenue per customer") {
    assertEquals(
      Projection.revenueByCustomer(events),
      Map("alice" -> Money(1000, "USD"), "bob" -> Money(2500, "USD"))
    )
  }

  test("top customers includes every customer when n is large") {
    assertEquals(Projection.topCustomers(events, 5).map(_._1).toSet, Set("alice", "bob"))
  }

  test("latest status follows the last event") {
    assertEquals(Projection.latestStatus(events)(second), OrderStatus.Shipped)
  }
