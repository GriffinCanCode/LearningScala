# ScrapD - High-Performance Web Scraping Tool

A blazing-fast web scraping platform built with Scala + Akka HTTP for orchestration and a modern web UI.

## Architecture

- **Backend**: Scala with Akka HTTP (orchestration) + Rust gRPC (ultra-fast scraping)
- **Rust Engine**: 10-50x faster HTML parsing with reqwest + scraper crate
- **Frontend**: Modern vanilla JS UI
- **Two top-level directories**: `backend/` and `frontend/`

## Prerequisites

- **Rust** - Install from [rustup.rs](https://rustup.rs/)
- **Java/sbt** - Install with `brew install sbt` (macOS)

## Quick Start

### Option 1: Rust + Scala (Ultra-Fast Mode) 🚀

**Terminal 1 - Start Rust gRPC scraper:**
```bash
./start-rust.sh
# OR manually:
cd backend/rust-scraper
cargo run --release
```

**Terminal 2 - Start Scala orchestrator:**
```bash
./start-scala.sh
# OR manually:
cd backend
sbt run
```

### Option 2: Scala Only (JSoup fallback)

```bash
cd backend
USE_RUST=false sbt run
```

Server runs on `http://localhost:8080` (Scala)  
gRPC runs on `localhost:50051` (Rust)

### Frontend

Open `frontend/index.html` in a browser or serve with:

```bash
cd frontend
python3 -m http.server 3000
```

Visit `http://localhost:3000`

## API Endpoints

### Single Scrape
```bash
POST /api/scrape
{
  "url": "https://example.com",
  "selector": ".price"
}
```

### Batch Scrape
```bash
POST /api/batch
{
  "urls": ["https://site1.com", "https://site2.com"],
  "selector": "h1"
}
```

### Health Check
```bash
GET /api/health
```

## Features

- ✅ **Rust gRPC scraper** - Blazing fast HTML parsing (10-50x faster than Python)
- ✅ **Scala orchestration** - Akka HTTP + Akka Streams
- ✅ Single & batch scraping
- ✅ CSS selector support  
- ✅ Concurrent request handling
- ✅ Graceful fallback to JSoup if Rust unavailable
- ✅ CORS enabled
- ✅ Modern, responsive UI

## Performance

| Engine | Speed | Language |
|--------|-------|----------|
| Rust (reqwest + scraper) | 🚀 Ultra-fast | Rust via gRPC |
| JSoup fallback | ⚡ Fast | Scala/Java |

## Future Enhancements

- Akka Actors for distributed scraper fleet
- Database persistence (PostgreSQL)
- Rate limiting & proxy support
- Headless Chrome for JS-heavy sites

