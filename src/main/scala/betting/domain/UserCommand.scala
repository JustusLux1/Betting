package betting.domain

import akka.actor.typed.ActorRef

import java.util.UUID
import scala.math.BigDecimal

sealed trait UserCommand

final case class User(
                       userId: UUID,
                       Age: BigDecimal,
                       surname: String,
                       name: String,
                       email: String,
                       balance: BigDecimal
                     ) extends UserCommand

final case class hasEnoughMoney(Money: BigDecimal) extends UserCommand


final case class GiveMoney(
                            money: BigDecimal
                          ) extends UserCommand

final case class GetBalance(replyTo: ActorRef[BigDecimal]) extends UserCommand
