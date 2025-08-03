ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.6"

lazy val root = (project in file("."))
  .enablePlugins(JavaAppPackaging)
  .settings(
    name := "meetup_example_k8s_app",
    libraryDependencies ++= Seq(
      "com.softwaremill.sttp.tapir" %% "tapir-http4s-server" % "1.9.10",
      "com.softwaremill.sttp.tapir" %% "tapir-json-circe" % "1.9.10",
      "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui-bundle" % "1.9.10",
      "org.http4s" %% "http4s-ember-server" % "0.23.25",
      "org.http4s" %% "http4s-ember-client" % "0.23.25",
      "org.http4s" %% "http4s-circe" % "0.23.25",
      "org.http4s" %% "http4s-dsl" % "0.23.25",
      "io.circe" %% "circe-generic" % "0.14.6",
      "io.circe" %% "circe-literal" % "0.14.6",
      "ch.qos.logback" % "logback-classic" % "1.4.14",
      "org.scalatest" %% "scalatest" % "3.2.17" % Test,
      "org.typelevel" %% "cats-effect-testing-scalatest" % "1.5.0" % Test,
      "io.circe" %% "circe-parser" % "0.14.6" % Test
    )
  )

