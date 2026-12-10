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
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val needsConfirmation = confirmationEmail != null && confirmationEmail == email.trim() && onConfirmEmail != null
    FreshCookScreenFrame(
        "Вход",
        "Возвращай свои продукты и рецепты",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { Text("С возвращением!", style = MaterialTheme.typography.titleLarge) }
            item {
                FreshCookTextField(
                    email,
                    {
                        email = it
                        onCredentialsChanged()
                    },
                    "Электронная почта",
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
                    "Пароль",
                    error = errors["password"],
                    enabled = !busy,
                )
            }
            item {
                FreshCookButton(
                    when {
                        needsConfirmation -> "Подтвердить почту"
                        requestError != null -> "Повторить"
                        else -> "Войти"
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
            item { TextButton(onClick = onRecover) { Text("Забыли пароль?") } }
            item { OutlineAction("Создать аккаунт", onRegister) }
            item { TextButton(onClick = onBack) { Text("Продолжить без входа") } }
        },
    )
}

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
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    FreshCookScreenFrame(
        "Регистрация",
        "Твои продукты останутся с тобой",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { FreshCookTextField(name, { name = it }, "Имя", placeholder = "Как тебя зовут?", error = errors["name"]) }
            item {
                FreshCookTextField(
                    email,
                    { email = it },
                    "Электронная почта",
                    placeholder = "name@example.com",
                    error = errors["email"],
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
            }
            item {
                FreshCookPasswordField(
                    password,
                    { password = it },
                    "Пароль",
                    placeholder = "Не менее 8 символов",
                    error = errors["password"],
                )
            }
            item {
                Text(
                    "Возможно, потребуется подтвердить адрес электронной почты.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                FreshCookButton(
                    if (requestError == null) "Зарегистрироваться" else "Повторить",
                    { onRegister(name, email, password) },
                    Modifier.fillMaxWidth(),
                    isLoading = busy,
                )
            }
            item { OutlineAction("Уже есть аккаунт", onBack) }
        },
    )
}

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
    var email by rememberSaveable { mutableStateOf("") }
    FreshCookScreenFrame(
        "Восстановление",
        "Вернём доступ к аккаунту",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { Text("Восстановить доступ", style = MaterialTheme.typography.titleLarge) }
            item { Text("Укажи email. Отправим письмо для смены пароля.", style = MaterialTheme.typography.bodyMedium) }
            item {
                FreshCookTextField(
                    email,
                    { email = it },
                    "Электронная почта",
                    error = errors["email"],
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
            }
            item {
                FreshCookButton(
                    if (requestError == null) "Отправить ссылку" else "Повторить",
                    { onRecover(email) },
                    Modifier.fillMaxWidth(),
                    isLoading = busy,
                )
            }
            item { OutlineAction("Вернуться ко входу", onBack) }
        },
    )
}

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
    var showLogoutConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showLogoutConfirmation && user != null) {
        FreshCookDialog(
            title = "Выйти из аккаунта?",
            confirmText = "Выйти",
            onDismiss = { showLogoutConfirmation = false },
            onConfirm = {
                showLogoutConfirmation = false
                if (!busy) onLogout()
            },
        ) {
            Text("Для повторного входа потребуется авторизация. Локальные продукты, рецепты и покупки останутся на устройстве.")
        }
    }
    FreshCookScreenFrame(
        "Мой аккаунт",
        "Данные, рецепты и настройки",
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
                item { FreshCookButton("Повторить", onRetrySession, Modifier.fillMaxWidth(), enabled = !busy) }
            }
            if (user == null) {
                item { FreshCookButton("Войти в аккаунт", onLogin, Modifier.fillMaxWidth()) }
                item {
                    Text(
                        "Без входа локальные продукты, покупки и план доступны на устройстве.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                item {
                    FreshCookProfileMenuRow("Личные данные", "Имя и адрес электронной почты", R.drawable.ic_pencil, onEdit)
                }
                item {
                    FreshCookProfileMenuRow("Безопасность", "Восстановление пароля", R.drawable.ic_lock, onSecurity)
                }
            }
            item { FreshCookProfileMenuRow("Синхронизация", "Данные на устройстве и облачная копия", R.drawable.ic_sync, onSync) }
            item { FreshCookProfileMenuRow("Настройки", "Тема и напоминания", R.drawable.ic_bell, onSettings) }
            if (user != null) {
                item {
                    FreshCookButton(
                        if (logoutError == null) "Выйти из аккаунта" else "Повторить",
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
    var name by rememberSaveable(user?.id) { mutableStateOf(user?.displayName.orEmpty()) }
    val photo =
        if (user != null && avatar != null && avatar.userId == user.id) {
            key(user.id) { rememberPhotoEditor("profile-avatar-${user.id}", avatar.imageUri) }
        } else {
            null
        }
    FreshCookScreenFrame(
        "Личные данные",
        "Изменение профиля",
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
                        title = "Фотография профиля",
                        removeDescription = "Фотография будет удалена из профиля после сохранения.",
                    )
                }
                item {
                    FreshCookButton(
                        "Сохранить фото",
                        { onSaveAvatar(user.id, photo.imageUri) },
                        Modifier.fillMaxWidth(),
                        enabled = !busy && !photo.busy && photo.imageUri != avatar.imageUri,
                    )
                }
                item {
                    Text(
                        if (photo.imageUri != avatar.imageUri) {
                            "Сначала сохрани фото профиля, затем имя. Фото хранится на этом устройстве."
                        } else {
                            "Фото профиля хранится на этом устройстве."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            item { FreshCookTextField(name, { name = it }, "Имя", error = errors["name"]) }
            item {
                FreshCookTextField(
                    user?.email.orEmpty(),
                    {},
                    "Электронная почта",
                    enabled = false,
                )
            }
            item {
                Text(
                    "Адрес электронной почты связан с авторизацией и здесь не редактируется.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            item {
                FreshCookButton(
                    if (requestError == null) "Сохранить имя" else "Повторить",
                    { onSave(name) },
                    Modifier.fillMaxWidth(),
                    enabled = user != null && photo?.busy != true && (photo == null || photo.imageUri == avatar?.imageUri),
                    isLoading = busy,
                )
            }
        },
    )
}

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
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showDeleteConfirmation) {
        FreshCookDialog(
            title = "Удалить аккаунт?",
            confirmText = "Удалить",
            onDismiss = { showDeleteConfirmation = false },
            onConfirm = {
                showDeleteConfirmation = false
                onDeleteAccount()
            },
        ) {
            Text(
                "Аккаунт Supabase будет удалён без возможности восстановления. " +
                    "Локальные продукты, рецепты и покупки останутся на этом устройстве.",
            )
        }
    }
    FreshCookScreenFrame(
        "Безопасность",
        "Защита аккаунта",
        darkTheme,
        onThemeChange,
        onBack,
        snackbarHost = snackbarHost,
        content = {
            item { Text("Смена пароля", style = MaterialTheme.typography.titleMedium) }
            item {
                Text(
                    "На адрес ${user?.email.orEmpty()} будет отправлена ссылка для восстановления пароля.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookButton(
                    if (recoveryError == null) "Отправить письмо" else "Повторить",
                    { user?.email?.let(onResetPassword) },
                    Modifier.fillMaxWidth(),
                    enabled = user != null,
                    isLoading = busy,
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
            item { Text("Удаление аккаунта", style = MaterialTheme.typography.titleMedium) }
            item {
                Text(
                    "Удаление безвозвратно. Операция требует развёрнутой функции delete-account на сервере.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FreshCookButton(
                    if (deleteError == null) "Удалить аккаунт" else "Повторить",
                    { showDeleteConfirmation = true },
                    Modifier.fillMaxWidth(),
                    enabled = user != null && !busy,
                    style = FreshCookButtonStyle.SECONDARY,
                )
            }
        },
    )
}
