use tonic::{transport::Server, Request, Response, Status};
use scraper::{Html, Selector};
use std::time::{SystemTime, UNIX_EPOCH};

pub mod scraper_proto {
    tonic::include_proto!("scraper");
}

use scraper_proto::{
    scraper_server::{Scraper, ScraperServer},
    ScrapeRequest, ScrapeResponse, BatchScrapeRequest, BatchScrapeResponse,
};

#[derive(Default)]
pub struct ScraperService {}

#[tonic::async_trait]
impl Scraper for ScraperService {
    async fn scrape_page(
        &self,
        request: Request<ScrapeRequest>,
    ) -> Result<Response<ScrapeResponse>, Status> {
        let req = request.into_inner();
        let result = scrape_url(&req.url, &req.selector).await;
        Ok(Response::new(result))
    }

    async fn batch_scrape(
        &self,
        request: Request<BatchScrapeRequest>,
    ) -> Result<Response<BatchScrapeResponse>, Status> {
        let req = request.into_inner();
        let mut results = Vec::new();
        
        // Process all URLs concurrently
        let futures: Vec<_> = req.urls.iter()
            .map(|url| scrape_url(url, &req.selector))
            .collect();
        
        for future in futures {
            results.push(future.await);
        }
        
        Ok(Response::new(BatchScrapeResponse { results }))
    }
}

async fn scrape_url(url: &str, selector_str: &str) -> ScrapeResponse {
    let timestamp = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .unwrap()
        .as_millis() as i64;

    // Fetch the page
    let body = match reqwest::get(url).await {
        Ok(response) => match response.text().await {
            Ok(text) => text,
            Err(e) => {
                return ScrapeResponse {
                    data: vec![],
                    timestamp,
                    success: false,
                    error: format!("Failed to read response: {}", e),
                };
            }
        },
        Err(e) => {
            return ScrapeResponse {
                data: vec![],
                timestamp,
                success: false,
                error: format!("Failed to fetch URL: {}", e),
            };
        }
    };

    // Parse HTML
    let document = Html::parse_document(&body);
    
    let selector = match Selector::parse(selector_str) {
        Ok(s) => s,
        Err(e) => {
            return ScrapeResponse {
                data: vec![],
                timestamp,
                success: false,
                error: format!("Invalid selector: {:?}", e),
            };
        }
    };

    // Extract data
    let data: Vec<String> = document
        .select(&selector)
        .map(|element| element.text().collect::<Vec<_>>().join(" ").trim().to_string())
        .filter(|s| !s.is_empty())
        .collect();

    ScrapeResponse {
        data,
        timestamp,
        success: true,
        error: String::new(),
    }
}

#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    let addr = "0.0.0.0:50051".parse()?;
    let scraper_service = ScraperService::default();

    println!("🦀 Rust Scraper gRPC server listening on {}", addr);

    Server::builder()
        .add_service(ScraperServer::new(scraper_service))
        .serve(addr)
        .await?;

    Ok(())
}

