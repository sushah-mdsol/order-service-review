package com.acme.orders

import java.util.UUID
import scala.collection.mutable
import scala.concurrent.{Await, ExecutionContext, Future}
import scala.concurrent.duration.*
import scala.util.Try

trait PaymentClient:
  def charge(customerId: String, amount: Money): Future[String]

trait PriceList:
  def priceOf(sku: Sku): Future[Money]

final class FulfilmentService(
    ledger: StockLedger,
    payments: PaymentClient,
    prices: PriceList,
    events: EventLog
)(using ec: ExecutionContext):

  private val priceCache = mutable.Map.empty[Sku, Money]
  private var processed = 0

  def fulfil(order: Order, discounts: List[Discount]): Future[Either[String, Order]] =
    val reservations = Future.sequence(order.lines.map(line => Future(reserve(line))))
    reservations
      .map { results =>
        if results.forall(identity) then
          val total = Pricing.total(order.lines, discounts)
          val txId = Await.result(withRetry(2)(payments.charge(order.customerId, total)), 10.seconds)
          println(s"charged ${order.customerId} $total tx=$txId")
          processed += 1
          events.append(StoredEvent(order.id, OrderEvent.Reserved, None, order.customerId))
          events.append(StoredEvent(order.id, OrderEvent.PaymentTaken, Some(total), order.customerId))
          OrderWorkflow.replay(order, List(OrderEvent.Reserved, OrderEvent.PaymentTaken))
        else Left(s"out of stock for order ${order.id}")
      }
      .recover { case e => Left(e.getMessage) }

  def processedCount: Int = processed

  def priceFor(sku: Sku): Future[Money] =
    priceCache.get(sku) match
      case Some(price) => Future.successful(price)
      case None =>
        prices.priceOf(sku).map { price =>
          priceCache(sku) = price
          price
        }

  def withRetry[A](attempts: Int)(task: => Future[A]): Future[A] =
    task.recoverWith { case _ if attempts > 0 => withRetry(attempts - 1)(task) }

  private def reserve(line: OrderLine): Boolean =
    ledger.reserve(line.sku, line.quantity)

  def parseQuantity(raw: String): Int =
    Try(raw.toInt).get
