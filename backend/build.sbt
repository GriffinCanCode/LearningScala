name := "scrapd-backend"
version := "0.1.0"
scalaVersion := "2.13.12"

lazy val akkaVersion = "2.8.5"
lazy val akkaHttpVersion = "10.5.3"

libraryDependencies ++= Seq(
  // Akka
  "com.typesafe.akka" %% "akka-actor-typed" % akkaVersion,
  "com.typesafe.akka" %% "akka-stream" % akkaVersion,
  "com.typesafe.akka" %% "akka-http" % akkaHttpVersion,
  "com.typesafe.akka" %% "akka-http-spray-json" % akkaHttpVersion,
  
  // Cats Effect
  "org.typelevel" %% "cats-effect" % "3.5.2",
  
  // JSON
  "io.circe" %% "circe-core" % "0.14.6",
  "io.circe" %% "circe-generic" % "0.14.6",
  "io.circe" %% "circe-parser" % "0.14.6",
  
  // HTTP Client
  "com.softwaremill.sttp.client3" %% "core" % "3.9.1",
  "com.softwaremill.sttp.client3" %% "circe" % "3.9.1",
  
  // Scraping
  "org.jsoup" % "jsoup" % "1.17.1",
  
  // gRPC for Rust integration
  "io.grpc" % "grpc-netty" % "1.59.0",
  "io.grpc" % "grpc-protobuf" % "1.59.0",
  "io.grpc" % "grpc-stub" % "1.59.0",
  "com.thesamet.scalapb" %% "scalapb-runtime-grpc" % "0.11.13"
)

PB.targets in Compile := Seq(
  scalapb.gen() -> (sourceManaged in Compile).value / "scalapb"
)

PB.protoSources in Compile := Seq(file("rust-scraper/proto"))


