package com.scrapd.scraper

import com.scrapd.models.ScrapeResponse
import scala.concurrent.Future

trait ScraperTrait {
  def scrapePage(url: String, selector: String): Future[ScrapeResponse]
  def batchScrape(urls: List[String], selector: String): Future[List[ScrapeResponse]]
}

