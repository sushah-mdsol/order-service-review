package com.acme.orders

import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import scala.concurrent.{Await, Future}
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration.*

class FulfilmentSuite extends munit.FunSuite:

  private val widget = Sku.unsafe("WIDGET1")
  private val gadget = Sku.unsafe("GADGET1")

  private def order(lines: OrderLine*) =
    Order(UUID.randomUUID(), "c-1", lines.toList, OrderStatus.New, Instant.EPOCH)

  private val prices = new PriceList:
    def priceOf(sku: Sku): Future[Money] = Future.successful(Money(1000, "USD"))

  private def service(ledger: StockLedger, payments: PaymentClient, log: EventLog = EventLog()) =
    FulfilmentService(ledger, payments, prices, log)

  private val approving = new PaymentClient:
    def charge(customerId: String, amount: Money): Future[String] = Future.successful("tx-1")

  test("fulfils an order when stock and payment succeed") {
    val ledger = StockLedger(Map(widget -> 5))
    val log = EventLog()
    val result = Await.result(
      service(ledger, approving, log).fulfil(order(OrderLine(widget, 2, Money(1000, "USD"))), Nil),
      5.seconds
    )
    assertEquals(result.map(_.status), Right(OrderStatus.Paid))
    assertEquals(ledger.available(widget), 3)
    assertEquals(log.all.size, 2)
  }

  test("reports out of stock") {
    val ledger = StockLedger(Map(widget -> 1))
    val result = Await.result(
      service(ledger, approving).fulfil(order(OrderLine(widget, 2, Money(1000, "USD"))), Nil),
      5.seconds
    )
    assert(result.isLeft)
  }

  test("retries a failed charge") {
    val calls = AtomicInteger(0)
    val flaky = new PaymentClient:
      def charge(customerId: String, amount: Money): Future[String] =
        if calls.incrementAndGet() == 1 then Future.failed(RuntimeException("timeout"))
        else Future.successful("tx-2")
    val ledger = StockLedger(Map(widget -> 5))
    val result = Await.result(
      service(ledger, flaky).fulfil(order(OrderLine(widget, 1, Money(1000, "USD"))), Nil),
      5.seconds
    )
    assertEquals(result.map(_.status), Right(OrderStatus.Paid))
    assertEquals(calls.get, 2)
  }

  test("parses quantities") {
    assertEquals(service(StockLedger(Map.empty), approving).parseQuantity("3"), 3)
  }
