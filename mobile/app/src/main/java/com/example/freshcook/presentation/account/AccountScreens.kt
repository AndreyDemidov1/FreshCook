package com.example.freshcook.presentation.account

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.input.KeyboardType
import com.example.freshcook.R
import com.example.freshcook.domain.model.AuthUser
import com.example.freshcook.presentation.common.FreshCookScreenFrame
import com.example.freshcook.presentation.media.PhotoEditorField
import com.example.freshcook.presentation.media.rememberPhotoEditor
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookDialog
import com.example.freshcook.presentation.ui.components.FreshCookPasswordField
import com.example.freshcook.presentation.ui.components.FreshCookProfileCard
import com.example.freshcook.presentation.ui.components.FreshCookProfileMenuRow
import com.example.freshcook.presentation.ui.components.FreshCookProfileState
import com.example.freshcook.presentation.ui.components.FreshCookTextField

@Composable
private fun OutlineAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FreshCookButton(
        text = label,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        style = FreshCookButtonStyle.SECONDARY,
    )
}

/** Renders the login screen from the supplied state and event callbacks. */
@Composable
fun LoginScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onRecover: () -> Unit,
    busy: Boolean,
    errors: Map<String, String>,
    snackbarHost: @Composable () -> Unit,
    requestError: String? = null,
    confirmationEmail: String? = null,
    onConfirmEmail: ((String) -> Unit)? = null,
    onCredentialsChanged: () -> Unit = {},
) {
    val texts = LocalResources.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val needsConfirmation = confirmationEmail != null && confirmationEmail == email.trim() && onConfirmEmail != null
    FreshCookScreenFrame(
        texts.getString(R.string.login),
        texts.getString(R.string.vozvraschay_svoi_produkty_i),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { Text(texts.getString(R.string.s_vozvrascheniem), style = MaterialTheme.typography.titleLarge) }
            item {
                FreshCookTextField(
                    email,
                    {
                        email = it
                        onCredentialsChanged()
                    },
                    texts.getString(R.string.email),
                    error = errors["email"],
                    enabled = !busy,
                    placeholder = "name@example.com",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
            }
            item {
                FreshCookPasswordField(
                    password,
                    {
                        password = it
                        onCredentialsChanged()
                    },
                    texts.getString(R.string.password),
                    error = errors["password"],
                    enabled = !busy,
                )
            }
            item {
                FreshCookButton(
                    when {
                        needsConfirmation -> texts.getString(R.string.confirm_email)
                        requestError != null -> texts.getString(R.string.retry)
                        else -> texts.getString(R.string.sign_in)
                    },
                    {
                        if (needsConfirmation) {
                            onConfirmEmail?.invoke(email.trim())
                        } else {
                            onLogin(email, password)
                        }
                    },
                    Modifier.fillMaxWidth(),
                    isLoading = busy,
                )
            }
            item { TextButton(onClick = onRecover) { Text(texts.getString(R.string.zabyli_parol)) } }
            item { OutlineAction(texts.getString(R.string.create_account), onRegister) }
            item { TextButton(onClick = onBack) { Text(texts.getString(R.string.prodolzhit_bez_vkhoda)) } }
        },
    )
}

/** Renders the register screen from the supplied state and event callbacks. */
@Composable
fun RegisterScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRegister: (String, String, String) -> Unit,
    busy: Boolean,
    errors: Map<String, String>,
    snackbarHost: @Composable () -> Unit,
    requestError: String? = null,
) {
    val texts = LocalResources.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    FreshCookScreenFrame(
        texts.getString(R.string.registration),
        texts.getString(R.string.tvoi_produkty_ostanutsya_s),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                FreshCookTextField(
                    name,
                    { name = it },
                    texts.getString(R.string.name),
                    placeholder = texts.getString(R.string.kak_tebya_zovut),
                    error = errors["name"],
                )
            }
            item {
                FreshCookTextField(
                    email,
                    { email = it },
                    texts.getString(R.string.email),
                    placeholder = "name@example.com",
                    error = errors["email"],
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
            }
            item {
                FreshCookPasswordField(
                    password,
                    { password = it },
                    texts.getString(R.string.password),
                    placeholder = texts.getString(R.string.ne_menee_simvolov),
                    error = errors["password"],
                )
            }
            item {
                Text(
                    texts.getString(R.string.podtverdi_adres_elektronnoy_pochty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                FreshCookButton(
                    if (requestError == null) texts.getString(R.string.zaregistrirovatsya) else texts.getString(R.string.retry),
                    { onRegister(name, email, password) },
                    Modifier.fillMaxWidth(),
                    isLoading = busy,
                )
            }
            item { OutlineAction(texts.getString(R.string.uzhe_est_akkaunt), onBack) }
        },
    )
}

/** Renders the recover screen from the supplied state and event callbacks. */
@Composable
fun RecoverScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRecover: (String) -> Unit,
    busy: Boolean,
    errors: Map<String, String>,
    snackbarHost: @Composable () -> Unit,
    requestError: String? = null,
) {
    val texts = LocalResources.current
    var email by rememberSaveable { mutableStateOf("") }
    FreshCookScreenFrame(
        texts.getString(R.string.recovery),
        texts.getString(R.string.vernyom_dostup_k_akkauntu),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { Text(texts.getString(R.string.vosstanovit_dostup), style = MaterialTheme.typography.titleLarge) }
            item { Text(texts.getString(R.string.ukazhi_email_otpravim_kod), style = MaterialTheme.typography.bodyMedium) }
            item {
                FreshCookTextField(
                    email,
                    { email = it },
                    texts.getString(R.string.email),
                    error = errors["email"],
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
            }
            item {
                FreshCookButton(
                    if (requestError == null) texts.getString(R.string.send_code) else texts.getString(R.string.retry),
                    { onRecover(email) },
                    Modifier.fillMaxWidth(),
                    isLoading = busy,
                )
            }
            item { OutlineAction(texts.getString(R.string.vernutsya_ko_vkhodu), onBack) }
        },
    )
}

/** Renders the profile screen from the supplied state and event callbacks. */
@Composable
fun ProfileScreen(
    user: AuthUser?,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onEdit: () -> Unit,
    onSettings: () -> Unit,
    onSecurity: () -> Unit,
    onSync: () -> Unit,
    onLogout: () -> Unit,
    busy: Boolean,
    snackbarHost: @Composable () -> Unit,
    avatarUri: String? = null,
    sessionError: String? = null,
    onRetrySession: () -> Unit = {},
    logoutError: String? = null,
) {
    val texts = LocalResources.current
    var showLogoutConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showLogoutConfirmation && user != null) {
        FreshCookDialog(
            title = texts.getString(R.string.vyyti_iz_akkaunta),
            confirmText = texts.getString(R.string.sign_out),
            onDismiss = { showLogoutConfirmation = false },
            onConfirm = {
                showLogoutConfirmation = false
                if (!busy) onLogout()
            },
        ) {
            Text(texts.getString(R.string.dlya_povtornogo_vkhoda_potrebuetsya))
        }
    }
    FreshCookScreenFrame(
        texts.getString(R.string.my_account),
        texts.getString(R.string.dannye_retsepty_i_nastroyki),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item {
                FreshCookProfileCard(
                    user?.displayName,
                    user?.email,
                    if (user == null) FreshCookProfileState.GUEST else FreshCookProfileState.SIGNED_IN,
                    avatarUri = avatarUri,
                )
            }
            if (sessionError != null) {
                item { FreshCookButton(texts.getString(R.string.retry), onRetrySession, Modifier.fillMaxWidth(), enabled = !busy) }
            }
            if (user == null) {
                item { FreshCookButton(texts.getString(R.string.voyti_v_akkaunt), onLogin, Modifier.fillMaxWidth()) }
                item {
                    Text(
                        texts.getString(R.string.bez_vkhoda_lokalnye_produkty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                item {
                    FreshCookProfileMenuRow(
                        texts.getString(R.string.lichnye_dannye),
                        texts.getString(R.string.imya_i_adres_elektronnoy),
                        R.drawable.ic_pencil,
                        onEdit,
                    )
                }
                item {
                    FreshCookProfileMenuRow(
                        texts.getString(R.string.bezopasnost),
                        texts.getString(R.string.password_recovery),
                        R.drawable.ic_lock,
                        onSecurity,
                    )
                }
            }
            item {
                FreshCookProfileMenuRow(
                    texts.getString(R.string.sync),
                    texts.getString(R.string.dannye_na_ustroystve_i),
                    R.drawable.ic_sync,
                    onSync,
                )
            }
            item {
                FreshCookProfileMenuRow(
                    texts.getString(R.string.settings),
                    texts.getString(R.string.tema_i_napominaniya),
                    R.drawable.ic_bell,
                    onSettings,
                )
            }
            if (user != null) {
                item {
                    FreshCookButton(
                        if (logoutError == null) texts.getString(R.string.vyyti_iz_akkaunta_2) else texts.getString(R.string.retry),
                        { showLogoutConfirmation = true },
                        Modifier.fillMaxWidth(),
                        enabled = !busy,
                        style = FreshCookButtonStyle.SECONDARY,
                    )
                }
            }
        },
    )
}

/** Renders the edit profile screen from the supplied state and event callbacks. */
@Composable
fun EditProfileScreen(
    user: AuthUser?,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    busy: Boolean,
    errors: Map<String, String>,
    snackbarHost: @Composable () -> Unit,
    avatar: ProfileAvatarState? = null,
    onSaveAvatar: (String, String?) -> Unit = { _, _ -> },
    requestError: String? = null,
) {
    val texts = LocalResources.current
    var name by rememberSaveable(user?.id) { mutableStateOf(user?.displayName.orEmpty()) }
    val photo =
        if (user != null && avatar != null && avatar.userId == user.id) {
            key(user.id) { rememberPhotoEditor("profile-avatar-${user.id}", avatar.imageUri) }
        } else {
            null
        }
    FreshCookScreenFrame(
        texts.getString(R.string.lichnye_dannye),
        texts.getString(R.string.izmenenie_profilya),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            if (photo != null && user != null && avatar != null) {
                item {
                    PhotoEditorField(
                        state = photo,
                        enabled = !busy,
                        title = texts.getString(R.string.profile_photo),
                        removeDescription = texts.getString(R.string.fotografiya_budet_udalena_iz),
                    )
                }
                item {
                    FreshCookButton(
                        texts.getString(R.string.sokhranit_foto),
                        { onSaveAvatar(user.id, photo.imageUri) },
                        Modifier.fillMaxWidth(),
                        enabled = !busy && !photo.busy && photo.imageUri != avatar.imageUri,
                    )
                }
                item {
                    Text(
                        if (photo.imageUri != avatar.imageUri) {
                            texts.getString(R.string.snachala_sokhrani_foto_profilya)
                        } else {
                            texts.getString(R.string.foto_profilya_khranitsya_na)
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            item { FreshCookTextField(name, { name = it }, texts.getString(R.string.name), error = errors["name"]) }
            item {
                FreshCookTextField(
                    user?.email.orEmpty(),
                    {},
                    texts.getString(R.string.email),
                    enabled = false,
                )
            }
            item {
                Text(
                    texts.getString(R.string.adres_elektronnoy_pochty_svyazan),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            item {
                FreshCookButton(
                    if (requestError == null) texts.getString(R.string.sokhranit_imya) else texts.getString(R.string.retry),
                    { onSave(name) },
                    Modifier.fillMaxWidth(),
                    enabled = user != null && photo?.busy != true && (photo == null || photo.imageUri == avatar?.imageUri),
                    isLoading = busy,
                )
            }
        },
    )
}

/** Renders the security screen from the supplied state and event callbacks. */
@Composable
fun SecurityScreen(
    user: AuthUser?,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onResetPassword: (String) -> Unit,
    onDeleteAccount: () -> Unit,
    busy: Boolean,
    snackbarHost: @Composable () -> Unit,
    recoveryError: String? = null,
    deleteError: String? = null,
) {
    val texts = LocalResources.current
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showDeleteConfirmation) {
        FreshCookDialog(
            title = texts.getString(R.string.udalit_akkaunt),
            confirmText = texts.getString(R.string.delete),
            onDismiss = { showDeleteConfirmation = false },
            onConfirm = {
                showDeleteConfirmation = false
                onDeleteAccount()
            },
        ) {
            Text(
                texts.getString(R.string.akkaunt_supabase_budet_udalyon) +
                    texts.getString(R.string.lokalnye_produkty_retsepty_i),
            )
        }
    }
    FreshCookScreenFrame(
        texts.getString(R.string.bezopasnost),
        texts.getString(R.string.zaschita_akkaunta),
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { Text(texts.getString(R.string.smena_parolya), style = MaterialTheme.typography.titleMedium) }
            item {
                Text(
                    texts.getString(R.string.na_adres_budet_otpravlen, user?.email.orEmpty()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookButton(
                    if (recoveryError == null) texts.getString(R.string.otpravit_pismo) else texts.getString(R.string.retry),
                    { user?.email?.let(onResetPassword) },
                    Modifier.fillMaxWidth(),
                    enabled = user != null,
                    isLoading = busy,
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
            item { Text(texts.getString(R.string.udalenie_akkaunta), style = MaterialTheme.typography.titleMedium) }
            item {
                Text(
                    texts.getString(R.string.udalenie_bezvozvratno_operatsiya_trebuet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookButton(
                    if (deleteError == null) texts.getString(R.string.udalit_akkaunt_2) else texts.getString(R.string.retry),
                    { showDeleteConfirmation = true },
                    Modifier.fillMaxWidth(),
                    enabled = user != null && !busy,
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
        },
    )
}
