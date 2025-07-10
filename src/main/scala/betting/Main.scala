package betting

import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import betting.actor.{BetActor, MainActor}
import betting.domain.{ActionConfirmation, AllBets, BetCommand, DeleteBet, GetBet, MainAllBets, MainCreateMatch, MainCreateUser, MainDeleteBet, MainGetBet, MainGetQueue, MainPlaceBet, MainPlaceBetNew, MainUpdateBet, PlaceBet, ReturnAllBets, ReturnBet, UpdateBet, UserCommand, printQueue}

import java.util.UUID
import scala.math.BigDecimal


object Main {
  def main(args: Array[String]): Unit = {
    val system = ActorSystem(MainActor(), "BettingSystem")

    // Temporary actor to receive reply
    val replyActor = system.systemActorOf(Behaviors.receiveMessage[BetCommand] {
      case ReturnBet(betOpt) =>
        if (betOpt == None) {
          println("no such betId was found")
        }
        else {
          println("Received reply: " + betOpt)
        }
        Behaviors.same
      case ActionConfirmation(message) =>
        println(message)
        Behaviors.same
      case ReturnAllBets(bets) =>
        println(bets.values)
        Behaviors.same
      case _ =>
        println("Unknown message")
        Behaviors.same
    }, "ReplyActor")

    val replyUserActor = system.systemActorOf(Behaviors.receiveMessage[UserCommand] {
      case printQueue(queue) =>
        println(queue.toString())
        Behaviors.same
      case _ =>
        println("Unknown message")
        Behaviors.same
    }, "replyUserActor")

    system ! MainCreateUser(UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"), 30, "Mustermann", "Max", "max@example.com", BigDecimal(100))
    system ! MainCreateMatch(
      UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      firstTeam = UUID.randomUUID(),
      secondTeam = UUID.randomUUID(),
      stadium = "Westfalenstadion",
      firstTeamWinsOdds = 1.2,
      secondTeamWinsOdds = 10,
      endsInDraw = 5,
      matchStarted = false,
      matchEnded = false
    )
    system ! MainPlaceBetNew(
      betId = UUID.randomUUID(),
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 0,
      stake = BigDecimal(50),

    )

    system ! MainPlaceBetNew(
      betId = UUID.randomUUID(),
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 0,
      stake = BigDecimal(5),

    )

    system ! MainPlaceBetNew(
      betId = UUID.randomUUID(),
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 0,
      stake = BigDecimal(7),

    )

    system ! MainPlaceBetNew(
      betId = UUID.randomUUID(),
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 0,
      stake = BigDecimal(222),

    )
    val tobetId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe669")

    system ! MainPlaceBetNew(
      betId = tobetId,
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 1,
      stake = BigDecimal(37),
    )
    Thread.sleep(2000)

    system ! MainGetQueue(UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"), replyUserActor)
    system ! MainAllBets(replyActor)

  }
}