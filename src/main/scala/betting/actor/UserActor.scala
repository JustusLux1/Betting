package betting.actor

import akka.actor.typed.{ActorRef, Behavior}
import akka.actor.typed.scaladsl.Behaviors
import betting.domain._
import ch.qos.logback.core.net.SyslogOutputStream

import java.util.UUID
import scala.collection.immutable.Queue

object UserActor {
  def apply(user: User, mainActor: ActorRef[MainCommand]): Behavior[UserCommand] =
    behavior(user, mainActor)

  private def behavior(user: User, mainActor: ActorRef[MainCommand]): Behavior[UserCommand] =
    Behaviors.receive { (context, message) =>
      message match {
        case User(userId, age, surname, name, email, balance, Queue()) =>
          val updatedUser = User(userId, age, surname, name, email, balance, Queue())
          context.log.info(s"User created")
          behavior(updatedUser, mainActor)

        case GetBalance(replyTo) =>
          replyTo ! user.balance
          Behaviors.same
        case GiveMoney(money) =>
          println("test")
          val updatedUser = User(user.userId, user.Age, user.surname, user.name, user.email, user.balance + money, user.betQueue)
          context.log.info("new Balance for User: " + user.userId + " " + (user.balance + money))
          behavior(updatedUser, mainActor)


        case AddNewBetToQueue(betId, userId, matchId, selection, stake) =>
          var queue = user.betQueue
          var updatedBalance = (user.balance - stake)
          var updatedUser = user.copy()
          if (queue.isEmpty) {
            println("1")

          }
          else {

            updatedBalance match {
              case x if x < 0 =>
                mainActor ! InfoLog(s"Cant place Bet $betId, not enough money on the account of $userId")
                queue = scala.collection.immutable.Queue.empty[Bet]
                behavior(user.copy(betQueue = queue), mainActor)
              case _ =>
                queue = queue.dequeue._2
            }


          }
          if (updatedBalance >= 0) {
            updatedUser = user.copy(balance = updatedBalance, betQueue = queue.enqueue(Bet(betId, userId, matchId, selection, stake, offeredOdds = 0)))
            mainActor ! PlaceCurrentBet(betId, userId, matchId, selection, stake)

          }


          behavior(updatedUser, mainActor)

        case ReturnQueue(replyTo) =>
          replyTo ! printQueue(user.betQueue)
          Behaviors.same

        case unknown =>
          context.log.warn(s"Unhandled message in UserActor: $unknown")
          Behaviors.same


      }


    }


}
