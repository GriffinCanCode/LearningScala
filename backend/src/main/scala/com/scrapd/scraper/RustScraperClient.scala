package com.scrapd.scraper

import io.grpc.{ManagedChannel, ManagedChannelBuilder}
import scraper.scraper.{ScraperGrpc, ScrapeRequest => GrpcScrapeRequest, BatchScrapeRequest => GrpcBatchScrapeRequest}
import com.scrapd.models.{ScrapeResponse, ScrapeRequest}
import scala.concurrent.{Future, ExecutionContext}
import scala.util.{Try, Success, Failure}

class RustScraperClient(host: String = "localhost", port: Int = 50051)(implicit ec: ExecutionContext) extends ScraperTrait {
  
  private val channel: ManagedChannel = ManagedChannelBuilder
    .forAddress(host, port)
    .usePlaintext()
    .build()
  
  private val stub = ScraperGrpc.stub(channel)

  def scrapePage(url: String, selector: String): Future[ScrapeResponse] = {
    val request = GrpcScrapeRequest(url = url, selector = selector)
    
    stub.scrapePage(request).map { response =>
      ScrapeResponse(
        data = response.data.toList,
        timestamp = response.timestamp,
        success = response.success
      )
    }.recover {
      case ex: Exception =>
        println(s"Rust gRPC failed, error: ${ex.getMessage}")
        ScrapeResponse(
          data = List(s"Error: ${ex.getMessage}"),
          timestamp = System.currentTimeMillis(),
          success = false
        )
    }
  }

  def batchScrape(urls: List[String], selector: String): Future[List[ScrapeResponse]] = {
    val request = GrpcBatchScrapeRequest(urls = urls, selector = selector)
    
    stub.batchScrape(request).map { response =>
      response.results.map { r =>
        ScrapeResponse(
          data = r.data.toList,
          timestamp = r.timestamp,
          success = r.success
        )
      }.toList
    }.recover {
      case ex: Exception =>
        println(s"Rust batch gRPC failed: ${ex.getMessage}")
        urls.map(_ => ScrapeResponse(
          data = List(s"Error: ${ex.getMessage}"),
          timestamp = System.currentTimeMillis(),
          success = false
        ))
    }
  }

  def shutdown(): Unit = {
    channel.shutdown()
  }
}

