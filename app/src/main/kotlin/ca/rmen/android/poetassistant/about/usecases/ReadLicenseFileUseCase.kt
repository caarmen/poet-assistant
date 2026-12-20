package ca.rmen.android.poetassistant.about.usecases

import android.content.Context
import android.util.Log
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class ReadLicenseFileUseCase
@Inject
constructor(
    @ApplicationContext private val context: Context,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    companion object {
        private val TAG = Constants.TAG + ReadLicenseFileUseCase::class.java.simpleName
    }

    suspend operator fun invoke(fileName: String) =
        withContext(ioDispatcher) {
            try {
                context.assets.open(fileName).bufferedReader().use { it.readText() }
            } catch (e: IOException) {
                Log.e(TAG, "Couldn't read license file $fileName: ${e.message}", e)
                ""
            }
        }
}
