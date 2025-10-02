#!/bin/bash
# Start Scala orchestrator

cd "$(dirname "$0")/backend"

echo "☕ Starting Scala HTTP Server on port 8080..."
sbt run

