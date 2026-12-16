package com.acme.orders

import java.util.UUID

object Projection:

  def historyByOrder(events: List[StoredEvent]): Map[UUID, StoredEvent] =
    events.map(e => e.orderId -> e).toMap

  def revenueByCustomer(events: List[StoredEvent]): Map[String, Money] =
    events
      .filter(_.event == OrderEvent.PaymentTaken)
      .groupBy(_.customerId)
      .map { case (customer, es) => customer -> es.flatMap(_.amount).reduce(_ + _) }

  def topCustomers(events: List[StoredEvent], n: Int): List[(String, Money)] =
    revenueByCustomer(events).toList.sortBy(_._2.cents).take(n)

  def latestStatus(events: List[StoredEvent]): Map[UUID, OrderStatus] =
    var result = Map.empty[UUID, OrderStatus]
    for e <- events do
      result = result.updated(e.orderId, statusAfter(e.event))
    result

  private def statusAfter(event: OrderEvent): OrderStatus = event match
    case OrderEvent.Reserved     => OrderStatus.Reserved
    case OrderEvent.PaymentTaken => OrderStatus.Paid
    case OrderEvent.Shipped      => OrderStatus.Shipped
    case OrderEvent.Delivered    => OrderStatus.Delivered
    case OrderEvent.Cancelled    => OrderStatus.Cancelled
    case OrderEvent.Refunded     => OrderStatus.Refunded
