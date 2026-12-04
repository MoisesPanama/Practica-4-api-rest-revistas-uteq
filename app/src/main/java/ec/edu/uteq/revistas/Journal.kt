package ec.edu.uteq.revistas

import org.json.JSONObject

data class Journal(
    val id: String,
    val name: String,
    val abbreviation: String,
    val description: String,
    val coverUrl: String
) {
    companion object {
        fun fromJson(json: JSONObject): Journal {
            return Journal(
                id = json.firstString("journal_id", "id"),
                name = json.firstString("name", "journal_name", "journal_title", "title")
                    .ifBlank { "Revista científica" },
                abbreviation = json.firstString("abbreviation"),
                description = json.firstString("description"),
                coverUrl = json.firstString("portada", "thumbnail", "cover")
            )
        }

        private fun JSONObject.firstString(vararg keys: String): String {
            return keys.firstNotNullOfOrNull { key ->
                optString(key).takeIf { it.isNotBlank() && it != "null" }
            } ?: ""
        }
    }
}
