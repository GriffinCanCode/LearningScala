package com.scrapd

import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.server.Route
import com.scrapd.api.ScraperRoutes
import com.scrapd.scraper.{ScraperService, RustScraperClient}
import scala.concurrent.ExecutionContext
import scala.io.StdIn

object Main extends App {
  implicit val system: ActorSystem[Nothing] = ActorSystem(Behaviors.empty, "scrapd-system")
  implicit val executionContext: ExecutionContext = system.executionContext

  // Try Rust gRPC first, fallback to Scala JSoup
  val useRust = sys.env.getOrElse("USE_RUST", "true").toBoolean
  
  val scraperService = if (useRust) {
    println("🦀 Using Rust gRPC scraper (ultra-fast mode)")
    new RustScraperClient()
  } else {
    println("☕ Using Scala JSoup scraper")
    new ScraperService()
  }
  
  val scraperRoutes = new ScraperRoutes(scraperService)
  
  val route: Route = scraperRoutes.routes

  val bindingFuture = Http().newServerAt("0.0.0.0", 8080).bind(route)

  println(s"Server online at http://localhost:8080/")
  println("Press RETURN to stop...")
  
  StdIn.readLine()
  bindingFuture
    .flatMap(_.unbind())
    .onComplete(_ => system.terminate())
}

