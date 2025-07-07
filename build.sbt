ThisBuild / scalaVersion := "2.13.14"

lazy val root = (project in file("."))
  .settings(
    name := "betting-platform",
    libraryDependencies ++= Seq(
      "com.typesafe.akka" %% "akka-actor-typed" % "2.8.5",
      "com.typesafe.akka" %% "akka-serialization-jackson" % "2.8.5",
      "ch.qos.logback" % "logback-classic" % "1.4.14"
    )
  )
