package com.acme.orders

class InventorySuite extends munit.FunSuite:

  private val sku = Sku.unsafe("WIDGET1")

  test("unknown sku has no stock entry") {
    assertEquals(InMemoryInventory().available(sku), None)
  }

  test("stores the available quantity") {
    val inventory = InMemoryInventory()
    inventory.set(sku, 7)
    assertEquals(inventory.available(sku), Some(7))
  }

  test("rejects negative stock") {
    intercept[IllegalArgumentException](InMemoryInventory().set(sku, -1))
  }
