package betting.domain

import akka.actor.typed.ActorRef

import java.util.UUID
import scala.math.BigDecimal

sealed trait MainCommand

final case class MainCreateUser(userId: UUID, age: BigDecimal, surname: String, name: String, email: String, balance: BigDecimal) extends MainCommand

final case class MainCreateMatch(
                                  matchId: UUID,
                                  firstTeam: UUID,
                                  secondTeam: UUID,
                                  stadium: String,
                                  firstTeamWinsOdds: BigDecimal,
                                  secondTeamWinsOdds: BigDecimal,
                                  endsInDraw: BigDecimal,
                                  matchStarted: Boolean,
                                  matchEnded: Boolean

                                ) extends MainCommand

final case class MainPlaceBet(
                               betId: UUID,
                               userId: UUID,
                               matchId: UUID,
                               selection: BigDecimal,
                               stake: BigDecimal,
                             ) extends MainCommand

final case class MainPlaceBetNew(
                                  betId: UUID,
                                  userId: UUID,
                                  matchId: UUID,
                                  selection: BigDecimal,
                                  stake: BigDecimal,
                                ) extends MainCommand

final case class PlaceCurrentBet(
                                  betId: UUID,
                                  userId: UUID,
                                  matchId: UUID,
                                  selection: BigDecimal,
                                  stake: BigDecimal,
                                ) extends MainCommand

final case class MainDeleteBet(betId: UUID, replyTo: ActorRef[ActionConfirmation])
  extends MainCommand

final case class MainGetBet(
                             betId: UUID,
                             replyTo: akka.actor.typed.ActorRef[ReturnBet]
                           ) extends MainCommand

final case class MainAllBets(
                              replyTo: ActorRef[ReturnAllBets]
                            ) extends MainCommand

final case class MainUpdateBet(betId: UUID,
                               newStake: BigDecimal,
                               newOdds: BigDecimal,
                               replyTo: ActorRef[ActionConfirmation]
                              ) extends MainCommand

final case class InfoLog(msg: String) extends MainCommand

final case class MainGetQueue(userId: UUID,
                              replyTo: ActorRef[printQueue]) extends MainCommand