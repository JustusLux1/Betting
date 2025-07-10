package betting.actor

import akka.actor.typed.{ActorRef, ActorSystem, Behavior}
import akka.actor.typed.scaladsl.Behaviors
import betting.domain._

import java.util.UUID
import akka.actor.typed.scaladsl.AskPattern._
import akka.util.Timeout

import scala.collection.immutable.Queue
import scala.concurrent.duration._
import scala.util.{Failure, Success}
import scala.concurrent.ExecutionContext

object MainActor {
  def apply(): Behavior[MainCommand] =
    Behaviors.setup { context =>
      val betActor = context.spawn(BetActor(), "BetActor")
      val matchActor = context.spawn(MatchActor(), "MatchActor")
      behavior(betActor, matchActor, Map.empty)
    }

  private def behavior(
                        betActor: ActorRef[BetCommand],
                        matchActor: ActorRef[MatchCommand],
                        userActors: Map[UUID, ActorRef[UserCommand]]
                      ): Behavior[MainCommand] =


    Behaviors.receive { (context, message) =>
      implicit val timeout: Timeout = 3.seconds
      implicit val scheduler = context.system.scheduler
      implicit val ec: ExecutionContext = context.executionContext
      message match {
        case InfoLog(msg) =>
          if (msg.equals("")) {

          }
          else {
            context.log.info(msg)
          }
          Behaviors.same


        case MainCreateUser(userId, age, surname, name, email, balance) =>
          val updatedUserActors = userActors + (userId -> ActorSystem(UserActor(User(userId, age, surname, name, email, balance, Queue()), context.self), "newChild"))
          context.log.info("User has been created" + userId)
          behavior(betActor, matchActor, updatedUserActors)
        case MainPlaceBet(betId, userId, matchId, selection, stake) =>
          print("wsdas")
          Behaviors.same
        case PlaceCurrentBet(betId, userId, matchId, selection, stake) =>


          context.ask(matchActor, (replyTo: ActorRef[BigDecimal]) => getOddsFromScenario(matchId, selection, replyTo)) {
            case Success(odds) =>
              betActor ! PlaceBet(betId = betId, userId = userId, matchId = matchId, selection = selection, stake = stake, offeredOdds = odds)
              InfoLog(s"$userId placed $stake € on game $matchId with odds $odds")
            case Failure(ex) =>
              InfoLog(s"Odds couldnt be loaded from $matchId")
          }

          Behaviors.same

        case MainDeleteBet(betId, replyTo) =>
          betActor ! DeleteBet(betId, userActors, replyTo)
          Behaviors.same

        case MainGetBet(betId, replyTo) =>
          betActor ! GetBet(betId, replyTo)
          Behaviors.same
        case MainAllBets(replyTo) =>
          betActor ! AllBets(replyTo)
          Behaviors.same
        case MainUpdateBet(betId, newStake, newOdds, replyTo) =>
          println(betId)
          betActor ! UpdateBet(betId, newStake, newOdds, replyTo)
          Behaviors.same
        case MainCreateMatch(matchId, firstTeam, secondTeam, stadium, firstTeamWinsOdds, secondTeamWinsOdds, endsInDraw, matchStarted, matchEnded) =>
          matchActor ! Match(matchId, firstTeam, secondTeam, stadium, firstTeamWinsOdds, secondTeamWinsOdds, endsInDraw, matchStarted, matchEnded)
          Behaviors.same


        case MainPlaceBetNew(betId, userId, matchId, selection, stake) =>
          userActors.get(userId) match {
            case Some(userActor) =>
              userActor ! AddNewBetToQueue(betId, userId, matchId, selection, stake)
              InfoLog(s"added $betId to Queue")


            case None =>
              context.log.warn(s"User $userId not found, cannot place bet.")
          }
          Behaviors.same
        case MainGetQueue(userId, replyTo) =>


          userActors.get(userId) match {
            case Some(userActor) =>
              userActor ! ReturnQueue(replyTo)


            case None =>
          }
          Behaviors.same
      }

    }
}
