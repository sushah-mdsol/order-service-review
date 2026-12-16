package com.acme.orders

import scala.math.BigDecimal.RoundingMode

object Pricing:
  private val TaxRate = BigDecimal("0.0825")

  def subtotal(lines: List[OrderLine]): Money =
    lines.map(_.total).reduce(_ + _)

  def applyDiscount(amount: Money, discount: Discount): Money =
    val afterPercent = amount.cents * (100 - discount.percentOff) / 100
    Money(afterPercent - discount.fixedCents, amount.currency)

  def tax(amount: Money): Money =
    val taxCents = (BigDecimal(amount.cents) * TaxRate).setScale(0, RoundingMode.HALF_UP).toLong
    Money(taxCents, amount.currency)

  def total(lines: List[OrderLine], discounts: List[Discount]): Money =
    val discount = Monoid.combineAll(discounts)
    val discounted = applyDiscount(subtotal(lines), discount)
    discounted + tax(discounted)
