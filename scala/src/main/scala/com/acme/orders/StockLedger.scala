package com.acme.orders

import java.util.concurrent.atomic.AtomicReference

final class StockLedger(initial: Map[Sku, Int]):
  private val stock = AtomicReference(initial)

  def available(sku: Sku): Int = stock.get().getOrElse(sku, 0)

  def reserve(sku: Sku, quantity: Int): Boolean =
    val current = stock.get()
    if current.getOrElse(sku, 0) >= quantity then
      stock.set(current.updated(sku, current(sku) - quantity))
      true
    else false

  def release(sku: Sku, quantity: Int): Unit =
    stock.updateAndGet(_.updatedWith(sku)(existing => Some(existing.getOrElse(0) + quantity)))
