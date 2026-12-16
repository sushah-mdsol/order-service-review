package com.acme.orders

final case class Money(cents: Long, currency: String):
  require(cents >= 0, s"cents must not be negative: $cents")

  def +(other: Money): Money =
    requireSameCurrency(other)
    Money(Math.addExact(cents, other.cents), currency)

  def -(other: Money): Money =
    requireSameCurrency(other)
    Money(cents - other.cents, currency)

  def *(factor: Long): Money = Money(Math.multiplyExact(cents, factor), currency)

  def isZero: Boolean = cents == 0

  private def requireSameCurrency(other: Money): Unit =
    require(currency == other.currency, s"currency mismatch: $currency vs ${other.currency}")

object Money:
  def zero(currency: String): Money = Money(0, currency)
