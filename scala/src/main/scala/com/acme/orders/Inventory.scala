package com.acme.orders

import scala.collection.concurrent.TrieMap

trait Inventory:
  def available(sku: Sku): Option[Int]
  def set(sku: Sku, quantity: Int): Unit

final class InMemoryInventory extends Inventory:
  private val stock = TrieMap.empty[Sku, Int]

  def available(sku: Sku): Option[Int] = stock.get(sku)

  def set(sku: Sku, quantity: Int): Unit =
    require(quantity >= 0, s"stock cannot be negative: $quantity")
    stock.put(sku, quantity)
