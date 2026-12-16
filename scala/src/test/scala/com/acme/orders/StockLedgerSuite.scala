package com.acme.orders

class StockLedgerSuite extends munit.FunSuite:

  private val widget = Sku.unsafe("WIDGET1")

  test("reserves when stock is available") {
    val ledger = StockLedger(Map(widget -> 5))
    assert(ledger.reserve(widget, 3))
    assertEquals(ledger.available(widget), 2)
  }

  test("refuses when stock is insufficient") {
    val ledger = StockLedger(Map(widget -> 2))
    assert(!ledger.reserve(widget, 3))
    assertEquals(ledger.available(widget), 2)
  }

  test("release gives stock back") {
    val ledger = StockLedger(Map(widget -> 2))
    ledger.release(widget, 3)
    assertEquals(ledger.available(widget), 5)
  }
