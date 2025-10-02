package com.scrapd.api

import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.model.headers._
import spray.json._
import com.scrapd.models._
import com.scrapd.models.JsonProtocol._
import com.scrapd.scraper.ScraperTrait
import scala.concurrent.ExecutionContext

class ScraperRoutes(scraperService: ScraperTrait)(implicit ec: ExecutionContext) {

  val routes: Route = 
    pathPrefix("api") {
      concat(
        // Single scrape endpoint
        path("scrape") {
          post {
            entity(as[String]) { body =>
              val request = body.parseJson.convertTo[ScrapeRequest]
              complete {
                scraperService.scrapePage(request.url, request.selector)
                  .map(_.toJson.prettyPrint)
              }
            }
          }
        },
        // Batch scrape endpoint
        path("batch") {
          post {
            entity(as[String]) { body =>
              val request = body.parseJson.convertTo[BatchScrapeRequest]
              complete {
                scraperService.batchScrape(request.urls, request.selector)
                  .map(results => BatchScrapeResponse(results).toJson.prettyPrint)
              }
            }
          }
        },
        // Health check
        path("health") {
          get {
            complete(StatusCodes.OK, """{"status":"ok"}""")
          }
        }
      )
    } ~
    // CORS headers
    respondWithHeaders(
      `Access-Control-Allow-Origin`.*,
      `Access-Control-Allow-Methods`(akka.http.scaladsl.model.HttpMethods.GET, akka.http.scaladsl.model.HttpMethods.POST, akka.http.scaladsl.model.HttpMethods.OPTIONS),
      `Access-Control-Allow-Headers`("Content-Type")
    ) {
      options {
        complete(StatusCodes.OK)
      }
    }
}

