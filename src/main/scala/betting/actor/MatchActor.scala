package betting.actor

import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import betting.domain._

import java.util.UUID

object MatchActor {
  def apply(): Behavior[MatchCommand] = behavior(Map.empty)

  private def behavior(state: Map[UUID, Match]): Behavior[MatchCommand] =
    Behaviors.receive { (context, message) =>
      message match {
        case Match(matchId, firstTeam, secondTeam, stadium, firstTeamWinsOdds, secondTeamWinsOdds, endsInDraw, matchStarted, matchEnded) =>
          val updatedState = state + (matchId -> Match(matchId, firstTeam, secondTeam, stadium, firstTeamWinsOdds, secondTeamWinsOdds, endsInDraw, matchStarted, matchEnded))
          context.log.info(s"Created Match with ID $matchId")
          behavior(updatedState)
        case getOddsFromScenario(matchId, outcome, replyTo) =>
          state.get(matchId) match {
            case Some(game) =>
              outcome.toInt match {
                case 0 => replyTo ! game.endsInDraw
                case 1 => replyTo ! game.firstTeamWinsOdds
                case 2 => replyTo ! game.secondTeamWinsOdds
                case _ => context.log.warn(s"Invalid outcome $outcome for match $matchId")
              }
            case None => context.log.warn(s"Match $matchId not found")
          }
          Behaviors.same
        case GetMatch(matchId, replyTo) =>
          replyTo ! state.get(matchId)
          Behaviors.same
      }
    }
}