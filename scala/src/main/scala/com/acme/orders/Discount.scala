package com.acme.orders

trait Semigroup[A]:
  def combine(a: A, b: A): A

trait Monoid[A] extends Semigroup[A]:
  def empty: A

object Monoid:
  def combineAll[A](values: List[A])(using m: Monoid[A]): A =
    values.foldLeft(m.empty)(m.combine)

final case class Discount(percentOff: Int, fixedCents: Long)

object Discount:
  val None: Discount = Discount(0, 0)

  def parse(code: String): Discount =
    val parts = code.split("-")
    parts(0) match
      case "PCT" => Discount(parts(1).toInt, 0)
      case "FIX" => Discount(0, parts(1).toLong)

  given Monoid[Discount] with
    def empty: Discount = None
    def combine(a: Discount, b: Discount): Discount =
      Discount((a.percentOff + b.percentOff) / 2, a.fixedCents + b.fixedCents)
