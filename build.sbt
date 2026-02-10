// ================================================================
// experiment/downgrade_2.12 — unified build forcing Scala 2.12.13
// Goal: Downgrade NucleusRV + HardFloat to match Vaquita's 2.12.13
// ================================================================

ThisBuild / version          := "3.2.0"
ThisBuild / scalaVersion     := "2.12.13"
ThisBuild / logBuffered in Test := false
ThisBuild / parallelExecution in Test := false
ThisBuild / trapExit         := false

// ---- Resolvers shared across all sub-projects ----
ThisBuild / resolvers ++= Seq(
  Resolver.sonatypeRepo("snapshots"),
  Resolver.sonatypeRepo("releases")
)

// ---- HardFloat (berkeley-hardfloat) ----
// Original: Scala 2.13.10, Chisel 3.5.6, scala-parallel-collections 1.0.4
// Change:   Scala 2.12.13 — remove scala-parallel-collections (built-in on 2.12)
//           Add macro-paradise plugin (required for Chisel macros on 2.12)
lazy val hardfloat = (project in file("berkeley-hardfloat")).settings(
  organization := "edu.berkeley.cs",
  name         := "hardfloat",
  scalaVersion := "2.12.13",
  Compile / scalaSource := baseDirectory.value / "hardfloat/src/main/scala",
  Test / scalaSource    := baseDirectory.value / "hardfloat/tests/src",
  Test / resourceDirectory := baseDirectory.value / "hardfloat/tests/resources",
  addCompilerPlugin("edu.berkeley.cs" % "chisel3-plugin" % "3.5.6" cross CrossVersion.full),
  addCompilerPlugin("org.scalamacros"  % "paradise"       % "2.1.1" cross CrossVersion.full),
  libraryDependencies ++= Seq(
    "edu.berkeley.cs" %% "chisel3"    % "3.5.6",
    "org.scalatest"   %% "scalatest"  % "3.2.0" % "test"
    // scala-parallel-collections REMOVED — built into 2.12 stdlib
  ),
  Test / testForkedParallel := true,
  scalacOptions ++= Seq(
    "-Xsource:2.11",
    "-language:reflectiveCalls",
    "-deprecation",
    "-feature",
    "-Xcheckinit"
  )
)

// ---- Vaquita vector coprocessor ----
// Original: Scala 2.12.13 (native!) — no changes needed
// vaquita/build.sbt is overridden to avoid conflicts; settings here
lazy val vaquita = (project in file("vaquita")).settings(
  organization := "com.github.merledu",
  name         := "vaquita",
  version      := "0.1.0",
  scalaVersion := "2.12.13",
  addCompilerPlugin("edu.berkeley.cs" % "chisel3-plugin" % "3.5.6" cross CrossVersion.full),
  addCompilerPlugin("org.scalamacros"  % "paradise"       % "2.1.1" cross CrossVersion.full),
  libraryDependencies ++= Seq(
    "edu.berkeley.cs" %% "chisel3"     % "3.5.6",
    "edu.berkeley.cs" %% "chiseltest"  % "0.5.6" % "test"
  ),
  scalacOptions ++= Seq(
    "-Xsource:2.11",
    "-language:reflectiveCalls",
    "-deprecation",
    "-feature",
    "-Xcheckinit"
  )
)

// ---- NucleusRV (root project) ----
// Original: Scala 2.13.10, Chisel 3.5.5, chisel-iotesters 2.5.6
// Change:   Scala 2.12.13, add macro-paradise, bump Chisel to 3.5.6
lazy val nucleusrv = (project in file(".")).settings(
  name := "nucleusrv",
  scalaVersion := "2.12.13",
  addCompilerPlugin("edu.berkeley.cs" % "chisel3-plugin" % "3.5.6" cross CrossVersion.full),
  addCompilerPlugin("org.scalamacros"  % "paradise"       % "2.1.1" cross CrossVersion.full),
  libraryDependencies ++= Seq(
    "edu.berkeley.cs" %% "chisel3"           % "3.5.6",
    "edu.berkeley.cs" %% "chisel-iotesters"  % "2.5.6",
    "edu.berkeley.cs" %% "chiseltest"        % "0.5.6" % "test",
    "org.scalatest"   %% "scalatest"         % "3.2.0" % "test"
  ),
  scalacOptions ++= Seq(
    "-Xsource:2.11",
    "-language:reflectiveCalls",
    "-deprecation",
    "-feature",
    "-Xcheckinit"
  ),
  javacOptions ++= Seq("-source", "1.8", "-target", "1.8")
).dependsOn(hardfloat, vaquita)

