package betting.actor

import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import betting.domain._

import java.util.UUID

object BetActor {
  def apply(): Behavior[BetCommand] = behavior(Map.empty)





  private def behavior(state: Map[UUID, Bet]): Behavior[BetCommand] =
    Behaviors.receive { (context, message) =>
      message match {
        case PlaceBet(betId, userId, matchId, selection, stake, offeredOdds) =>
          val updatedState = state + (betId -> Bet(betId, userId, matchId, selection, stake, offeredOdds))

          behavior(updatedState)

        case GetBet(betId, replyTo) =>
          replyTo ! ReturnBet(state.get(betId))
          Behaviors.same

        case DeleteBet(betId, userActors, replyTo) =>
          state.get(betId) match {
            case Some(betToDelete) =>
              val updatedState = state - betId
              val userToRewardMoney = betToDelete.userId

              userActors.get(userToRewardMoney) match {
                case Some(userActor) =>
                  userActor ! GiveMoney(betToDelete.stake)
                  replyTo ! ActionConfirmation("Bet has been deleted and money refunded.")
                  println(userActor + "refund:" + betToDelete.stake)
                  behavior(updatedState)

                case None =>
                  replyTo ! ActionConfirmation(s"Bet deleted, but refund failed: user $userToRewardMoney not found.")
                  behavior(updatedState)
              }

            case None =>
              replyTo ! ActionConfirmation("Bet could not be found.")
              Behaviors.same
          }
        case AllBets(replyTo) =>
          replyTo ! ReturnAllBets(state)
          Behaviors.same

        case UpdateBet(betId, newStake, newOdds, replyTo) =>
          state.get(betId) match {
            case Some(existingBet) =>
              // Bet mit neuen Werten kopieren
              print("Ja es gibt die bet")
              val updatedBet = existingBet.copy(
                stake = newStake,
                offeredOdds = newOdds
              )
              println("Bet wird geändert nr:" + newStake)
              val updatedState = state + (betId -> updatedBet)
              replyTo ! ActionConfirmation("succesful update")
              behavior(updatedState)

            case None =>
              println("Ne es gibt die bet nicht")
              replyTo ! ActionConfirmation("no such Bet with" + betId + "was found")
              Behaviors.same
          }

      }
    }
}