package betting.domain

import akka.actor.typed.ActorRef

import java.util.UUID
import scala.math.BigDecimal

sealed trait BetCommand

final case class PlaceBet(
                           betId: UUID,
                           userId: UUID,
                           matchId: UUID,
                           selection: BigDecimal,
                           stake: BigDecimal,
                           offeredOdds: BigDecimal
                         ) extends BetCommand

final case class DeleteBet(betId: UUID, userActors: Map[UUID, ActorRef[UserCommand]], replyTo: ActorRef[ActionConfirmation])
  extends BetCommand

final case class ActionConfirmation(
                                     message: String
                                   ) extends BetCommand


final case class GetBet(
                         betId: UUID,
                         replyTo: akka.actor.typed.ActorRef[ReturnBet]
                       ) extends BetCommand

final case class ReturnBet(
                            result: Option[Bet]
                          ) extends BetCommand

final case class Bet(
                      betId: UUID,
                      userId: UUID,
                      matchId: UUID,
                      selection: BigDecimal,
                      stake: BigDecimal,
                      offeredOdds: BigDecimal
                    ) extends BetCommand {

}

final case class AllBets(
                          replyTo: ActorRef[ReturnAllBets]
                        ) extends BetCommand

final case class ReturnAllBets(
                                bets: Map[UUID, Bet]
                              ) extends BetCommand

final case class UpdateBet(betId: UUID,
                           newStake: BigDecimal,
                           newOdds: BigDecimal,
                           replyTo: ActorRef[ActionConfirmation]
                          ) extends BetCommand

