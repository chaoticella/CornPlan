val scala3Version = "3.3.3"

lazy val root = project
  .in(file("."))
  .settings(
    name := "cornplan",
    version := "1.0.0",
    scalaVersion := scala3Version,
    libraryDependencies ++= Seq(
      "com.lihaoyi" %% "cask" % "0.9.4",
      "org.xerial" % "sqlite-jdbc" % "3.45.2.0"
    ),
    run / fork := true
  )
