package com.scrapd.models

import spray.json._

case class ScrapeRequest(url: String, selector: String)
case class ScrapeResponse(data: List[String], timestamp: Long, success: Boolean)
case class BatchScrapeRequest(urls: List[String], selector: String)
case class BatchScrapeResponse(results: List[ScrapeResponse])

object JsonProtocol extends DefaultJsonProtocol {
  implicit val scrapeRequestFormat: RootJsonFormat[ScrapeRequest] = jsonFormat2(ScrapeRequest)
  implicit val scrapeResponseFormat: RootJsonFormat[ScrapeResponse] = jsonFormat3(ScrapeResponse)
  implicit val batchScrapeRequestFormat: RootJsonFormat[BatchScrapeRequest] = jsonFormat2(BatchScrapeRequest)
  implicit val batchScrapeResponseFormat: RootJsonFormat[BatchScrapeResponse] = jsonFormat1(BatchScrapeResponse)
}

