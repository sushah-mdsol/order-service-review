package com.acme.orders

import java.util.UUID
import scala.collection.concurrent.TrieMap

final case class StoredEvent(orderId: UUID, event: OrderEvent, amount: Option[Money], customerId: String)

final class EventLog:
  private val events = TrieMap.empty[UUID, List[StoredEvent]]

  def append(stored: StoredEvent): Unit =
    events.updateWith(stored.orderId) {
      case Some(existing) => Some(existing :+ stored)
      case None           => Some(List(stored))
    }

  def eventsFor(orderId: UUID): List[StoredEvent] = events.getOrElse(orderId, Nil)

  def all: List[StoredEvent] = events.values.flatten.toList
