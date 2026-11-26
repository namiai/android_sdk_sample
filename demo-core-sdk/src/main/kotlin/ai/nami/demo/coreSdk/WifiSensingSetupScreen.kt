package ai.nami.demo.coreSdk

import ai.nami.demo.coreSdk.common.SkyNetScaffold
import ai.nami.sdk.NamiSDK
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WifiSensingSetupUiState(
    val isLoading: Boolean = false,
    val isInitialized: Boolean = false,
    val errorMessage: String? = null
)

class WifiSensingSetupViewModel : ViewModel() {
    private val mutableUiState = MutableStateFlow(WifiSensingSetupUiState())
    val uiState: StateFlow<WifiSensingSetupUiState> = mutableUiState.asStateFlow()

    fun initialize(sessionCode: String) {
        if (mutableUiState.value.isLoading) return

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isLoading = true, isInitialized = false, errorMessage = null)
            }
            try {
                val initialized = NamiSDK.init(sessionCode.trim())
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        isInitialized = initialized,
                        errorMessage = if (initialized) null else "Unable to initialize NamiSDK."
                    )
                }
            } catch (error: Exception) {
                mutableUiState.update {
                    it.copy(
                        isLoading = false,
                        isInitialized = false,
                        errorMessage = error.message ?: "Unable to initialize NamiSDK."
                    )
                }
            }
        }
    }
}

@Composable
fun WifiSensingSetupScreen(
    onInitialized: () -> Unit,
    onBack: () -> Unit,
    viewModel: WifiSensingSetupViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var sessionCode by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.isInitialized) {
        if (uiState.isInitialized) {
            onInitialized()
        }
    }

    SkyNetScaffold(
        title = "Wi-Fi sensing setup",
        onBack = onBack,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        OutlinedTextField(
            value = sessionCode,
            onValueChange = { sessionCode = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Session code") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    if (sessionCode.isNotBlank()) {
                        viewModel.initialize(sessionCode)
                    }
                }
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = sessionCode.isNotBlank() && !uiState.isLoading,
            onClick = {
                focusManager.clearFocus()
                viewModel.initialize(sessionCode)
            }
        ) {
            Text("Initialize and continue")
        }
    }
}
