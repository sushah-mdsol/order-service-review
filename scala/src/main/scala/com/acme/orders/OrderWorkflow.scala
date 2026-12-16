package com.acme.orders

enum OrderEvent:
  case Reserved
  case PaymentTaken
  case Shipped
  case Delivered
  case Cancelled
  case Refunded

object OrderWorkflow:

  def transition(order: Order, event: OrderEvent): Either[String, Order] =
    (order.status, event) match
      case (OrderStatus.New, OrderEvent.Reserved)            => Right(order.withStatus(OrderStatus.Reserved))
      case (OrderStatus.Reserved, OrderEvent.PaymentTaken)   => Right(order.withStatus(OrderStatus.Paid))
      case (OrderStatus.Paid, OrderEvent.Shipped)            => Right(order.withStatus(OrderStatus.Shipped))
      case (OrderStatus.Shipped, OrderEvent.Delivered)       => Right(order.withStatus(OrderStatus.Delivered))
      case (_, OrderEvent.Cancelled)                         => Right(order.withStatus(OrderStatus.Cancelled))
      case (OrderStatus.Cancelled, OrderEvent.Refunded)      => Right(order.withStatus(OrderStatus.Refunded))
      case (status, event) if status == OrderStatus.Failed   => Left(s"order already failed, ignoring $event")
      case _                                                 => Right(order)

  def replay(order: Order, events: List[OrderEvent]): Either[String, Order] =
    events.foldLeft[Either[String, Order]](Right(order)) { (acc, event) =>
      acc.flatMap(transition(_, event))
    }
