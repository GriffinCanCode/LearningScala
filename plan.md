Rust is the perfect choice here - it's blazing fast at parsing HTML/text and has excellent Scala interop through JNI or gRPC. Plus, Rust's scraping ecosystem has gotten really good.

Architecture: Scala + Rust Power Combo
Rust Side (ultra-fast scraping engine):

reqwest - Async HTTP client with connection pooling
scraper - HTML parsing with CSS selectors (faster than Python's BeautifulSoup)
tokio - Async runtime for massive concurrency
headless_chrome - For JavaScript-heavy sites
Exposed via tonic (gRPC) for high-performance RPC
Scala Side (orchestration & business logic):

Akka Actors coordinating Rust scraper fleet
Akka Streams for data transformation pipelines
ScalaPB for gRPC client
Cats Effect for functional error handling
Why this combo rocks:

Rust parses HTML 10-50x faster than Python
Zero GC pauses in the scraping layer
Both languages have excellent type safety
Can handle thousands of concurrent requests
Rust scraper service:

rust
use tonic::{transport::Server, Request, Response, Status};
use scraper::{Html, Selector};
use reqwest;

#[derive(Default)]
pub struct ScraperService {}

#[tonic::async_trait]
impl Scraper for ScraperService {
    async fn scrape_page(
        &self,
        request: Request<ScrapeRequest>,
    ) -> Result<Response<ScrapeResponse>, Status> {
        let url = request.into_inner().url;
        
        // Fetch with reqwest (connection reuse, compression)
        let body = reqwest::get(&url)
            .await?
            .text()
            .await?;
        
        // Parse with scraper (super fast)
        let document = Html::parse_document(&body);
        let selector = Selector::parse(".price").unwrap();
        
        let prices: Vec<String> = document
            .select(&selector)
            .map(|el| el.text().collect())
            .collect();
        
        Ok(Response::new(ScrapeResponse { 
            data: prices 
        }))
    }
}
Scala orchestrator:

scala
class ScraperOrchestrator extends Actor {
  val rustClient = ScraperGrpc.stub(channel)
  
  def receive = {
    case BatchScrape(urls) =>
      // Fire off parallel requests to Rust scrapers
      val futures = urls.map { url =>
        rustClient.scrapePage(ScrapeRequest(url))
      }
      
      // Process results as they come in via Akka Streams
      Source(futures)
        .mapAsync(10)(identity)
        .via(validateData)
        .via(enrichWithMetadata)
        .runWith(PostgresSink)
  }
}
Real-world use case: Build a price tracker for Jordan shoes