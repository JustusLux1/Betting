package betting.domain

import akka.actor.typed.ActorRef

import java.util.UUID
import scala.collection.immutable.Queue
import scala.math.BigDecimal

sealed trait UserCommand

final case class User(
                       userId: UUID,
                       Age: BigDecimal,
                       surname: String,
                       name: String,
                       email: String,
                       balance: BigDecimal,
                       betQueue: Queue[Bet]
                     ) extends UserCommand

final case class DequeueBet(betId: UUID) extends UserCommand

final case class hasEnoughMoney(Money: BigDecimal) extends UserCommand

final case class EnqueueBet(bet: Bet) extends UserCommand

final case class GiveMoney(
                            money: BigDecimal
                          ) extends UserCommand

final case class AddNewBetToQueue(betId: UUID,
                                  userId: UUID,
                                  matchId: UUID,
                                  selection: BigDecimal,
                                  stake: BigDecimal) extends UserCommand

final case class GetBalance(replyTo: ActorRef[BigDecimal]) extends UserCommand

final case class ReturnQueue(replyTo: ActorRef[printQueue]) extends UserCommand

final case class printQueue(queue: Queue[Bet]) extends UserCommand