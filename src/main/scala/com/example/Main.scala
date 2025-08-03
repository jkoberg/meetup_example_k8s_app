
package com.example

import cats.effect._
import cats.syntax.all._
import com.comcast.ip4s._
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.Server
import sttp.tapir._
import sttp.tapir.server.http4s.Http4sServerInterpreter
import sttp.tapir.swagger.bundle.SwaggerInterpreter
import sttp.tapir.json.circe._
import sttp.tapir.generic.auto._
import io.circe.generic.auto._

case class Health(status: String, timestamp: Long)
case class HelloResponse(message: String, timestamp: Long)

object Main extends IOApp {

  // Health check endpoint
  val healthEndpoint: PublicEndpoint[Unit, Unit, Health, Any] =
    endpoint.get
      .in("health")
      .out(jsonBody[Health])
      .description("Health check endpoint")

  // Hello endpoint
  val helloEndpoint: PublicEndpoint[Option[String], Unit, HelloResponse, Any] =
    endpoint.get
      .in("hello")
      .in(query[Option[String]]("name"))
      .out(jsonBody[HelloResponse])
      .description("Hello endpoint with optional name parameter")

  // Route implementations
  val healthRoute = Http4sServerInterpreter[IO]().toRoutes(healthEndpoint.serverLogic { _ =>
    IO.pure(Right(Health("ok", System.currentTimeMillis())))
  })

  val helloRoute = Http4sServerInterpreter[IO]().toRoutes(helloEndpoint.serverLogic { name =>
    val greeting = name.fold("Hello, World!")(n => s"Hello, $n!")
    IO.pure(Right(HelloResponse(greeting, System.currentTimeMillis())))
  })

  // Generate OpenAPI documentation
  val apiEndpoints = List(healthEndpoint, helloEndpoint)
  val swaggerRoutes = Http4sServerInterpreter[IO]().toRoutes(
    SwaggerInterpreter().fromEndpoints[IO](apiEndpoints, "Example K8s App", "1.0.0")
  )

  // Combine all routes
  val allRoutes = healthRoute <+> helloRoute <+> swaggerRoutes

  def run(args: List[String]): IO[ExitCode] = {
    EmberServerBuilder
      .default[IO]
      .withHost(ipv4"0.0.0.0")
      .withPort(port"8080")
      .withHttpApp(allRoutes.orNotFound)
      .build
      .use { server =>
        IO.println(s"Server started at ${server.address}") >>
        IO.println("Available endpoints:") >>
        IO.println("  GET /health - Health check") >>
        IO.println("  GET /hello?name=<name> - Hello endpoint") >>
        IO.println("  GET /docs - Swagger UI") >>
        IO.never
      }
  }
}