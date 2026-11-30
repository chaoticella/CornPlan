package cornplan.web

import java.net.URLDecoder

/**
 * Helper Fungsional Murni untuk mem-parsing Form URL-Encoded dari Request HTTP
 */
object FormParser {

  def parse(body: String): Map[String, String] = {
    if (body == null || body.trim.isEmpty) Map.empty
    else {
      body
        .split("&")
        .flatMap { pair =>
          val parts = pair.split("=", 2)
          if (parts.length == 2) {
            val k = URLDecoder.decode(parts(0), "UTF-8")
            val v = URLDecoder.decode(parts(1), "UTF-8")
            Some(k -> v)
          } else if (parts.length == 1 && parts(0).nonEmpty) {
            val k = URLDecoder.decode(parts(0), "UTF-8")
            Some(k -> "")
          } else None
        }
        .toMap
    }
  }

  def getDouble(form: Map[String, String], key: String, default: Double): Double = {
    form.get(key).flatMap(v => scala.util.Try(v.toDouble).toOption).getOrElse(default)
  }

  def getString(form: Map[String, String], key: String, default: String): String = {
    form.get(key).filter(_.nonEmpty).getOrElse(default)
  }
}
