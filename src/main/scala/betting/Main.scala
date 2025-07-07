package betting

import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import betting.actor.{BetActor, MainActor}
import betting.domain.{ActionConfirmation, AllBets, BetCommand, DeleteBet, GetBet, MainAllBets, MainCreateMatch, MainCreateUser, MainDeleteBet, MainGetBet, MainPlaceBet, MainUpdateBet, PlaceBet, ReturnAllBets, ReturnBet, UpdateBet}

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
    system ! MainPlaceBet(
      betId = UUID.randomUUID(),
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 0,
      stake = BigDecimal(50),

    )
    val tobetId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe663")
    system ! MainPlaceBet(
      betId = tobetId,
      userId = UUID.fromString("3ee530ca-23ab-4c47-8f75-b4eebfcfe663"),
      matchId = UUID.fromString("3ee530ca-23ab-4c47-8f75-24eebfcfe666"),
      selection = 1,
      stake = BigDecimal(70),
    )


  }
}