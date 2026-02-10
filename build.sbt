// See README.md for license details.
// ============================================================
// EXPERIMENT: experiment/upgrade_2.13
// Force ALL sub-projects to Scala 2.13.10 + unified Chisel 3.5.6
// ============================================================

def scalacOptionsVersion(scalaVersion: String): Seq[String] = {
  Seq() ++ {
    CrossVersion.partialVersion(scalaVersion) match {
      case Some((2, scalaMajor: Long)) if scalaMajor < 12 => Seq()
      case _ => Seq("-Xsource:2.13.0")
    }
  }
}

def javacOptionsVersion(scalaVersion: String): Seq[String] = {
  Seq() ++ {
    CrossVersion.partialVersion(scalaVersion) match {
      case Some((2, scalaMajor: Long)) if scalaMajor < 12 =>
        Seq("-source", "1.7", "-target", "1.7")
      case _ =>
        Seq("-source", "1.8", "-target", "1.8")
    }
  }
}

// -------- Global settings for ALL projects --------
ThisBuild / version := "3.2.0"
ThisBuild / scalaVersion := "2.13.10"
ThisBuild / logBuffered in Test := false
ThisBuild / parallelExecution in Test := false
ThisBuild / trapExit := false
ThisBuild / resolvers ++= Seq(
  Resolver.sonatypeRepo("snapshots"),
  Resolver.sonatypeRepo("releases")
)

val chiselVersion  = "3.5.6"
val defaultVersions = Map(
  "chisel3" -> chiselVersion,
  "chisel-iotesters" -> "2.5.6"
)

// -------- Sub-project: hardfloat --------
lazy val hardfloat = (project in file("berkeley-hardfloat")).settings(
  scalaVersion := "2.13.10"
)

// -------- Sub-project: vaquita (vector coprocessor) --------
lazy val vaquita = (project in file("vaquita")).settings(
  scalaVersion := "2.13.10",
  name := "vaquita",
  libraryDependencies ++= Seq(
    "edu.berkeley.cs" %% "chisel3" % chiselVersion,
    "edu.berkeley.cs" %% "chiseltest" % "0.5.6" % "test"
  ),
  scalacOptions ++= Seq(
    "-Xsource:2.13",
    "-language:reflectiveCalls",
    "-deprecation",
    "-feature",
    "-Xcheckinit",
    "-Ymacro-annotations"   // replaces macro-paradise on 2.13
  ),
  addCompilerPlugin("edu.berkeley.cs" % "chisel3-plugin" % chiselVersion cross CrossVersion.full)
  // NOTE: macro-paradise is NOT needed on 2.13; -Ymacro-annotations replaces it
)

// -------- Root project: nucleusrv --------
lazy val nucleusrv = (project in file(".")).settings(
  name := "nucleusrv",
  libraryDependencies ++= Seq("chisel3","chisel-iotesters").map {
    dep: String => "edu.berkeley.cs" %% dep % sys.props.getOrElse(dep + "Version", defaultVersions(dep))
  } ++ Seq(
    "edu.berkeley.cs" %% "chiseltest" % "0.5.6" % "test",
    "org.scalatest" %% "scalatest" % "3.2.0" % "test"
  ),
  addCompilerPlugin("edu.berkeley.cs" % "chisel3-plugin" % chiselVersion cross CrossVersion.full),
  scalacOptions ++= scalacOptionsVersion(scalaVersion.value),
  javacOptions ++= javacOptionsVersion(scalaVersion.value)
).dependsOn(hardfloat, vaquita)
