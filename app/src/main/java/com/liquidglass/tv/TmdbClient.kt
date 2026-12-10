package com.liquidglass.tv
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection

data class Movie(val id: Int, val title: String, val poster: String?, val rating: Double)
object TmdbClient {
 fun popular(apiKey: String): List<Movie> {
  require(apiKey.isNotBlank())
  val key = URLEncoder.encode(apiKey, "UTF-8")
  val connection = URL("https://api.themoviedb.org/3/movie/popular?language=en-IN&api_key=$key").openConnection() as HttpsURLConnection
  connection.connectTimeout = 10000
  connection.readTimeout = 10000
  try {
   val data = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONArray("results")
   return (0 until data.length()).map { i ->
    val item = data.getJSONObject(i)
    Movie(item.getInt("id"), item.optString("title"), if(item.isNull("poster_path")) null else "https://image.tmdb.org/t/p/w342" + item.getString("poster_path"), item.optDouble("vote_average",0.0))
   }
  } finally { connection.disconnect() }
 }
}
