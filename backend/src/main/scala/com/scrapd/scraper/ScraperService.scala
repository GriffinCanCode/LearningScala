package com.scrapd.scraper

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import scala.concurrent.{Future, ExecutionContext}
import scala.util.{Try, Success, Failure}
import scala.jdk.CollectionConverters._
import com.scrapd.models._

class ScraperService(implicit ec: ExecutionContext) extends ScraperTrait {

  def scrapePage(url: String, selector: String): Future[ScrapeResponse] = Future {
    Try {
      val doc: Document = Jsoup.connect(url)
        .userAgent("Mozilla/5.0")
        .timeout(10000)
        .get()
      
      val elements = doc.select(selector).asScala.toList
      val data = elements.map(_.text())
      
      ScrapeResponse(
        data = data,
        timestamp = System.currentTimeMillis(),
        success = true
      )
    } match {
      case Success(response) => response
      case Failure(ex) =>
        println(s"Scraping failed for $url: ${ex.getMessage}")
        ScrapeResponse(
          data = List(s"Error: ${ex.getMessage}"),
          timestamp = System.currentTimeMillis(),
          success = false
        )
    }
  }

  def batchScrape(urls: List[String], selector: String): Future[List[ScrapeResponse]] = {
    Future.sequence(urls.map(url => scrapePage(url, selector)))
  }
}

