package ec.edu.uteq.revistas

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley

class JournalApi(context: Context) {
    private val requestQueue: RequestQueue = Volley.newRequestQueue(context.applicationContext)

    fun loadJournals(
        onSuccess: (List<Journal>) -> Unit,
        onError: () -> Unit
    ) {
        val request = JsonArrayRequest(
            Request.Method.GET,
            JOURNALS_URL,
            null,
            { response ->
                val journals = List(response.length()) { index ->
                    Journal.fromJson(response.getJSONObject(index))
                }
                onSuccess(journals)
            },
            { onError() }
        )
        request.tag = REQUEST_TAG
        requestQueue.add(request)
    }

    fun cancelRequests() {
        requestQueue.cancelAll(REQUEST_TAG)
    }

    companion object {
        const val JOURNALS_URL = "https://revistas.uteq.edu.ec/ws/journals.php"
        private const val REQUEST_TAG = "uteq-journals"
    }
}
