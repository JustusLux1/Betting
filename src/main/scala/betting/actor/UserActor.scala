package betting.actor

import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import betting.domain._
import ch.qos.logback.core.net.SyslogOutputStream

import java.util.UUID

object UserActor {
  def apply(user: User): Behavior[UserCommand] = behavior(user)

  private def behavior(user: User): Behavior[UserCommand] =
    Behaviors.receive { (context, message) =>
      message match {
        case User(userId, age, surname, name, email, balance) =>
          val updatedUser = User(userId, age, surname, name, email, balance)
          context.log.info(s"User created")
          behavior(updatedUser)

        case GetBalance(replyTo) =>
          replyTo ! user.balance
          Behaviors.same
        case GiveMoney(money) =>
          println("test")
          val updatedUser = User(user.userId, user.Age, user.surname, user.name, user.email, user.balance + money)
          context.log.info("new Balance for User: " + user.userId + " " + (user.balance + money))
          behavior(updatedUser)
      }
    }


}
