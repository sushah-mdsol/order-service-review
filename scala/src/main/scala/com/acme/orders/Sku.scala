package com.acme.orders

opaque type Sku = String

object Sku:
  private val Format = "[A-Z0-9]{3,12}".r

  def from(value: String): Either[String, Sku] = value match
    case Format() => Right(value)
    case _        => Left(s"invalid sku: $value")

  def unsafe(value: String): Sku =
    from(value).fold(message => throw IllegalArgumentException(message), identity)

  extension (sku: Sku) def value: String = sku
