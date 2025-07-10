package betting.domain

import akka.actor.typed.ActorRef

import java.util.UUID
import scala.math.BigDecimal

sealed trait MatchCommand

final case class Match(
                        matchId: UUID,
                        firstTeam: UUID,
                        secondTeam: UUID,
                        stadium: String,
                        firstTeamWinsOdds: BigDecimal,
                        secondTeamWinsOdds: BigDecimal,
                        endsInDraw: BigDecimal,
                        matchStarted: Boolean,
                        matchEnded: Boolean

                      ) extends MatchCommand

final case class GetMatch(
                           matchId: UUID,
                           replyTo: ActorRef[Option[Match]]
                         ) extends MatchCommand

final case class getOddsFromScenario(matchId: UUID,
                                     outcome: BigDecimal,
                                     replyTo: ActorRef[BigDecimal]) extends MatchCommand



