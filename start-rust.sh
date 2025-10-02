#!/bin/bash
# Start Rust gRPC scraper service

cd "$(dirname "$0")/backend/rust-scraper"

echo "🦀 Starting Rust gRPC Scraper on port 50051..."
cargo run --release

