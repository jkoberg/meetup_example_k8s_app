package com.example

import cats.syntax.all.*
import cats.effect.IO
import cats.effect.testing.scalatest.AsyncIOSpec
import org.http4s.*
import org.http4s.implicits.*
import org.scalatest.flatspec.AsyncFlatSpec
import org.scalatest.matchers.should.Matchers
import io.circe.parser.*
import org.typelevel.ci.CIStringSyntax
import sttp.tapir.server.http4s.Http4sServerInterpreter
import sttp.tapir.swagger.bundle.SwaggerInterpreter

class MainSpec extends AsyncFlatSpec with AsyncIOSpec with Matchers {

  val healthRoute = Http4sServerInterpreter[IO]().toRoutes(Main.healthEndpoint.serverLogic { _ =>
    IO.pure(Right(Health("ok", System.currentTimeMillis())))
  })

  val helloRoute = Http4sServerInterpreter[IO]().toRoutes(Main.helloEndpoint.serverLogic { name =>
    val greeting = name.fold("Hello, World!")(n => s"Hello, $n!")
    IO.pure(Right(HelloResponse(greeting, System.currentTimeMillis())))
  })

  val apiEndpoints = List(Main.healthEndpoint, Main.helloEndpoint)
  val swaggerRoutes = Http4sServerInterpreter[IO]().toRoutes(
    SwaggerInterpreter().fromEndpoints[IO](apiEndpoints, "Example K8s App", "1.0.0")
  )

  val testRoutes = healthRoute <+> helloRoute <+> swaggerRoutes

  "Health endpoint" should "return OK status" in {
    val request = Request[IO](Method.GET, uri"/health")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      IO {
        response.status shouldBe Status.Ok
        response.headers.get(ci"Content-Type").map(_.head.value) should contain("application/json")
      }
    }
  }

  it should "return valid health JSON" in {
    val request = Request[IO](Method.GET, uri"/health")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      response.bodyText.compile.string.map { body =>
        val json = parse(body).right.get
        (json \\ "status").head.asString should contain("ok")
        (json \\ "timestamp").head.asNumber.isDefined shouldBe true
      }
    }
  }

  "Hello endpoint" should "return default greeting" in {
    val request = Request[IO](Method.GET, uri"/hello")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      response.bodyText.compile.string.map { body =>
        val json = parse(body).right.get
        (json \\ "message").head.asString should contain("Hello, World!")
      }
    }
  }

  it should "return personalized greeting with name parameter" in {
    val request = Request[IO](Method.GET, uri"/hello?name=Alice")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      response.bodyText.compile.string.map { body =>
        val json = parse(body).right.get
        (json \\ "message").head.asString should contain("Hello, Alice!")
      }
    }
  }

  "OpenAPI documentation endpoint" should "return OpenAPI spec as JSON" in {
    val request = Request[IO](Method.GET, uri"/docs/openapi.json")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      IO {
        response.status shouldBe Status.Ok
        response.headers.get(ci"Content-Type").map(_.head.value) should contain("application/json")
      }
    }
  }

  it should "contain valid OpenAPI specification" in {
    val request = Request[IO](Method.GET, uri"/docs/openapi.json")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      response.bodyText.compile.string.map { body =>
        val json = parse(body).right.get
        
        // Check for OpenAPI version
        (json \\ "openapi").head.asString.isDefined shouldBe true
        
        // Check for info section
        val info = json \\ "info"
        info.nonEmpty shouldBe true
        (info.head \\ "title").head.asString should contain("Example K8s App")
        (info.head \\ "version").head.asString should contain("1.0.0")
        
        // Check for paths section with our endpoints
        val paths = json \\ "paths"
        paths.nonEmpty shouldBe true
        val pathsObj = paths.head.asObject.get
        pathsObj.contains("/health") shouldBe true
        pathsObj.contains("/hello") shouldBe true
      }
    }
  }

  it should "serve Swagger UI HTML page" in {
    val request = Request[IO](Method.GET, uri"/docs")
    
    testRoutes.orNotFound.run(request).flatMap { response =>
      response.bodyText.compile.string.map { body =>
        response.status shouldBe Status.Ok
        body should include("swagger-ui")
        body should include("Swagger UI")
      }
    }
  }
}