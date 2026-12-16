package com.acme.orders

import java.time.Instant
import java.util.UUID

enum OrderStatus:
  case New, Reserved, Paid, Shipped, Delivered, Cancelled, Refunded, Failed

final case class OrderLine(sku: Sku, quantity: Int, unitPrice: Money):
  require(quantity > 0, s"quantity must be positive: $quantity")

  def total: Money = unitPrice * quantity

final case class Order(
    id: UUID,
    customerId: String,
    lines: List[OrderLine],
    status: OrderStatus,
    createdAt: Instant
):
  require(lines.nonEmpty, "an order needs at least one line")

  def withStatus(newStatus: OrderStatus): Order = copy(status = newStatus)
