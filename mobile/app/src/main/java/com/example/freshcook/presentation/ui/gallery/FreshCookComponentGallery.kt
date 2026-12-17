package com.example.freshcook.presentation.ui.gallery

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.ui.components.FreshCookActionRow
import com.example.freshcook.presentation.ui.components.FreshCookActionRowStyle
import com.example.freshcook.presentation.ui.components.FreshCookBannerStyle
import com.example.freshcook.presentation.ui.components.FreshCookBottomNavigation
import com.example.freshcook.presentation.ui.components.FreshCookButton
import com.example.freshcook.presentation.ui.components.FreshCookButtonStyle
import com.example.freshcook.presentation.ui.components.FreshCookCategoryCard
import com.example.freshcook.presentation.ui.components.FreshCookCategoryChip
import com.example.freshcook.presentation.ui.components.FreshCookDeviceCard
import com.example.freshcook.presentation.ui.components.FreshCookInfoBanner
import com.example.freshcook.presentation.ui.components.FreshCookIngredientInputRow
import com.example.freshcook.presentation.ui.components.FreshCookNotice
import com.example.freshcook.presentation.ui.components.FreshCookNoticeType
import com.example.freshcook.presentation.ui.components.FreshCookPasswordField
import com.example.freshcook.presentation.ui.components.FreshCookPersonalRecipeRow
import com.example.freshcook.presentation.ui.components.FreshCookPortionStepper
import com.example.freshcook.presentation.ui.components.FreshCookProductCard
import com.example.freshcook.presentation.ui.components.FreshCookProfileCard
import com.example.freshcook.presentation.ui.components.FreshCookProfileMenuRow
import com.example.freshcook.presentation.ui.components.FreshCookProfileState
import com.example.freshcook.presentation.ui.components.FreshCookQuantityUnitRow
import com.example.freshcook.presentation.ui.components.FreshCookRecipeCard
import com.example.freshcook.presentation.ui.components.FreshCookRecipePhotoField
import com.example.freshcook.presentation.ui.components.FreshCookScreenState
import com.example.freshcook.presentation.ui.components.FreshCookSelectionRow
import com.example.freshcook.presentation.ui.components.FreshCookShoppingItemRow
import com.example.freshcook.presentation.ui.components.FreshCookStatePanel
import com.example.freshcook.presentation.ui.components.FreshCookStatusBadge
import com.example.freshcook.presentation.ui.components.FreshCookSyncState
import com.example.freshcook.presentation.ui.components.FreshCookSyncStatusCard
import com.example.freshcook.presentation.ui.components.FreshCookTab
import com.example.freshcook.presentation.ui.components.FreshCookTextField
import com.example.freshcook.presentation.ui.components.FreshCookTopAppBar
import com.example.freshcook.presentation.ui.components.FreshnessStatus
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

/** Интерактивная галерея дизайн-системы. Это не готовые экраны приложения. */
@Composable
fun FreshCookComponentGalleryDemo(startInDarkTheme: Boolean = isSystemInDarkTheme()) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    var darkTheme by rememberSaveable { mutableStateOf(startInDarkTheme) }
    var selectedTab by rememberSaveable { mutableStateOf(FreshCookTab.PRODUCTS) }
    var showProfile by rememberSaveable { mutableStateOf(false) }

    FreshCookTheme(darkTheme = darkTheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                FreshCookTopAppBar(
                    title = if (showProfile) "Мой аккаунт" else "Дизайн-система",
                    subtitle = if (showProfile) "Данные, рецепты и настройки" else "Компоненты FreshCook по макетам Figma",
                    darkTheme = darkTheme,
                    onThemeChange = {
                        dismissKeyboard()
                        darkTheme = it
                    },
                    onBackClick =
                        if (showProfile) {
                            (
                                {
                                    dismissKeyboard()
                                    showProfile = false
                                }
                            )
                        } else {
                            null
                        },
                    onProfileClick = {
                        dismissKeyboard()
                        showProfile = true
                    },
                )
            },
            bottomBar = {
                FreshCookBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = {
                        dismissKeyboard()
                        selectedTab = it
                        showProfile = false
                    },
                )
            },
        ) { innerPadding ->
            GalleryContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun GalleryContent(modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    var productName by remember { mutableStateOf("Молоко") }
    var productQuantity by remember { mutableStateOf("200") }
    var productUnit by remember { mutableStateOf("г") }
    var demoPassword by rememberSaveable { mutableStateOf("FreshCook123!") }
    var chosenCategory by remember { mutableStateOf("Молочные") }
    var creamPurchased by remember { mutableStateOf(false) }
    var breadPurchased by remember { mutableStateOf(true) }
    var portions by remember { mutableIntStateOf(2) }
    var accountName by remember { mutableStateOf("name") }
    var accountEmail by remember { mutableStateOf("name@example.com") }
    var recipeTitle by remember { mutableStateOf("Паста с грибами") }
    var recipeTime by remember { mutableStateOf("25") }
    val recipeSteps =
        remember {
            mutableStateListOf(GalleryRecipeStep(0, "Отвари макароны до готовности"))
        }
    var nextStepId by remember { mutableIntStateOf(1) }
    var backupProducts by remember { mutableStateOf(true) }
    var backupRecipes by remember { mutableStateOf(true) }
    var backupShopping by remember { mutableStateOf(true) }
    var backupSettings by remember { mutableStateOf(true) }
    val demoIngredients =
        remember {
            mutableStateListOf(GalleryIngredient(0, "Макароны", "200", "г"))
        }
    var nextIngredientId by remember { mutableIntStateOf(1) }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                // На пустом месте экрана снимаем фокус с поля и скрываем клавиатуру.
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    })
                }.verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GallerySectionTitle("Информационные блоки")
        FreshCookInfoBanner(
            title = "3 продукта требуют внимания",
            description = "Пора выбрать, что приготовить",
        )
        FreshCookInfoBanner(
            title = "Копия данных",
            description = "Последняя синхронизация: не выполнена",
            style = FreshCookBannerStyle.INFO,
        )

        GallerySectionTitle("Категории")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FreshCookCategoryCard(
                name = "Молочные",
                itemCount = 6,
                iconRes = R.drawable.ic_milk,
                onClick = { dismissKeyboard() },
                modifier = Modifier.weight(1f),
            )
            FreshCookCategoryCard(
                name = "Овощи",
                itemCount = 4,
                iconRes = R.drawable.ic_carrot,
                onClick = { dismissKeyboard() },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FreshCookCategoryCard(
                name = "Крупы",
                itemCount = 8,
                iconRes = R.drawable.ic_wheat,
                onClick = { dismissKeyboard() },
                modifier = Modifier.weight(1f),
            )
            FreshCookCategoryCard(
                name = "Мясо",
                itemCount = 2,
                iconRes = R.drawable.ic_meat,
                onClick = { dismissKeyboard() },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Молочные", "Овощи").forEach { category ->
                FreshCookCategoryChip(
                    label = category,
                    selected = chosenCategory == category,
                    onClick = {
                        dismissKeyboard()
                        chosenCategory = category
                    },
                )
            }
        }

        GallerySectionTitle("Карточки продуктов")
        FreshCookProductCard(
            name = "Молоко",
            quantityText = "1 л",
            storagePlace = "Холодильник",
            expiryText = "до 02.11",
            status = FreshnessStatus.EXPIRING,
            placeholderRes = R.drawable.ic_bottle_of_milk,
            onClick = { dismissKeyboard() },
        )
        FreshCookProductCard(
            name = "Йогурт",
            quantityText = "2 шт.",
            storagePlace = "Холодильник",
            expiryText = "до 03.11",
            status = FreshnessStatus.FRESH,
            placeholderRes = R.drawable.ic_yogurt,
            onClick = { dismissKeyboard() },
        )
        FreshCookProductCard(
            name = "Твёрдый сыр",
            quantityText = "200 г",
            storagePlace = "Холодильник",
            expiryText = "до 09.11",
            status = FreshnessStatus.FRESH,
            placeholderRes = R.drawable.ic_cheese,
            onClick = { dismissKeyboard() },
        )

        GallerySectionTitle("Рецепты")
        FreshCookRecipeCard(
            name = "Паста с грибами",
            cookingMinutes = 25,
            servings = 2,
            availableIngredients = 5,
            totalIngredients = 6,
            imageRes = R.drawable.img_pasta_mushrooms,
            onClick = { dismissKeyboard() },
        )
        FreshCookRecipeCard(
            name = "Овощной омлет",
            cookingMinutes = 15,
            servings = 1,
            availableIngredients = 4,
            totalIngredients = 4,
            onClick = { dismissKeyboard() },
        )
        FreshCookRecipeCard(
            name = "Загрузка рецепта",
            cookingMinutes = 0,
            servings = 0,
            availableIngredients = 0,
            totalIngredients = 0,
            isLoading = true,
        )
        FreshCookPortionStepper(portions = portions, onPortionsChange = {
            dismissKeyboard()
            portions = it
        })

        GallerySectionTitle("Список покупок")
        FreshCookShoppingItemRow(
            name = "Сливки",
            quantityText = "100 мл",
            checked = creamPurchased,
            isManual = false,
            onCheckedChange = {
                dismissKeyboard()
                creamPurchased = it
            },
        )
        FreshCookShoppingItemRow(
            name = "Хлеб",
            quantityText = "1 шт.",
            checked = breadPurchased,
            isManual = true,
            onCheckedChange = {
                dismissKeyboard()
                breadPurchased = it
            },
        )

        GallerySectionTitle("Поля ввода")
        FreshCookTextField(
            value = productName,
            onValueChange = { productName = it },
            label = "Название продукта",
            placeholder = "Название продукта",
        )
        FreshCookQuantityUnitRow(
            quantity = productQuantity,
            onQuantityChange = { productQuantity = it },
            unit = productUnit,
            onUnitChange = { productUnit = it },
            quantityError = if (productQuantity.isBlank()) "Укажите количество" else null,
        )

        GallerySectionTitle("Поле пароля")
        FreshCookPasswordField(
            value = demoPassword,
            onValueChange = { demoPassword = it },
            label = "Пароль",
            placeholder = "Введите пароль",
        )

        GallerySectionTitle("Кнопки")
        FreshCookButton(text = "Добавить продукт", onClick = { dismissKeyboard() }, modifier = Modifier.fillMaxWidth())
        FreshCookButton(
            text = "Изменить",
            onClick = { dismissKeyboard() },
            modifier = Modifier.fillMaxWidth(),
            style = FreshCookButtonStyle.SECONDARY,
        )
        FreshCookButton(text = "Сохранение", onClick = { dismissKeyboard() }, isLoading = true, modifier = Modifier.fillMaxWidth())
        FreshCookButton(text = "Недоступно", onClick = { dismissKeyboard() }, enabled = false, modifier = Modifier.fillMaxWidth())

        GallerySectionTitle("Профиль")
        FreshCookProfileCard(
            userName = "Name",
            email = "name@example.com",
            state = FreshCookProfileState.SIGNED_IN,
        )
        FreshCookProfileMenuRow(
            title = "Редактировать профиль",
            description = "Имя и электронная почта",
            iconRes = R.drawable.ic_pencil,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "Мои рецепты",
            description = "Созданные и сохранённые блюда",
            iconRes = R.drawable.ic_recipe,
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "Синхронизация",
            description = "Резервное копирование",
            iconRes = R.drawable.ic_sync,
            onClick = { dismissKeyboard() },
        )

        // Продолжение той же галереи: элементы из макетов 21–26, а не новые экраны.
        GallerySectionTitle("Поля профиля и выбор фотографии")
        FreshCookTextField(
            value = accountName,
            onValueChange = { accountName = it },
            label = "Имя",
        )
        FreshCookTextField(
            value = accountEmail,
            onValueChange = { accountEmail = it },
            label = "Электронная почта",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        FreshCookActionRow(
            text = "Изменить фото профиля",
            iconRes = R.drawable.ic_user_big,
            style = FreshCookActionRowStyle.FILLED,
            onClick = { dismissKeyboard() },
        )
        FreshCookNotice(
            message = "При изменении почты понадобится её подтвердить.",
            type = FreshCookNoticeType.WARNING,
        )

        GallerySectionTitle("Безопасность: сессии и действия")
        FreshCookProfileMenuRow(
            title = "Электронная почта",
            description = "Подтверждена",
            iconRes = R.drawable.ic_user,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "Изменить пароль",
            description = "Переустановить пароль",
            iconRes = R.drawable.ic_lock,
            onClick = { dismissKeyboard() },
        )
        FreshCookDeviceCard(deviceName = "Текущее устройство", sessionDescription = "Android · активный сеанс")
        FreshCookNotice("Перед выходом синхронизируйте локальные изменения.")
        FreshCookButton(
            text = "Выйти на всех устройствах",
            onClick = { dismissKeyboard() },
            style = FreshCookButtonStyle.SECONDARY,
            modifier = Modifier.fillMaxWidth(),
        )

        GallerySectionTitle("Синхронизация: статус и выбор данных")
        FreshCookSyncStatusCard(state = FreshCookSyncState.NOT_CONNECTED)
        FreshCookSelectionRow(
            label = "Продукты и сроки",
            iconRes = R.drawable.ic_fridge,
            checked = backupProducts,
            onCheckedChange = {
                dismissKeyboard()
                backupProducts = it
            },
        )
        FreshCookSelectionRow(
            label = "Собственные рецепты",
            iconRes = R.drawable.ic_recipe,
            checked = backupRecipes,
            onCheckedChange = {
                dismissKeyboard()
                backupRecipes = it
            },
        )
        FreshCookSelectionRow(
            label = "Список покупок",
            iconRes = R.drawable.ic_bag,
            checked = backupShopping,
            onCheckedChange = {
                dismissKeyboard()
                backupShopping = it
            },
        )
        FreshCookSelectionRow(
            label = "Настройки",
            iconRes = R.drawable.ic_bell,
            checked = backupSettings,
            onCheckedChange = {
                dismissKeyboard()
                backupSettings = it
            },
        )
        FreshCookNotice("Синхронизация станет доступна после подключения API и авторизации.")
        FreshCookSyncStatusCard(state = FreshCookSyncState.COMPLETED, statusText = "Пример состояния: копия сохранена")

        GallerySectionTitle("Строки настроек")
        FreshCookProfileMenuRow(
            title = "Тема оформления",
            description = "Светлая / тёмная",
            iconRes = R.drawable.ic_sun,
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "Напоминания о сроках",
            description = "За 3 дня до окончания",
            iconRes = R.drawable.ic_calendar,
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "Единицы измерения",
            description = "Граммы и миллилитры",
            iconRes = R.drawable.ic_recipe,
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "Места хранения",
            description = "Холодильник, морозильник, кладовая",
            iconRes = R.drawable.ic_fridge,
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = { dismissKeyboard() },
        )
        FreshCookProfileMenuRow(
            title = "О FreshCook",
            description = "Версия 0.1",
            iconRes = R.drawable.ic_check_large,
            onClick = { dismissKeyboard() },
        )

        GallerySectionTitle("Компактные карточки своих рецептов")
        FreshCookPersonalRecipeRow(
            name = "Овощной омлет",
            description = "Свой рецепт · 15 минут",
            onClick = { dismissKeyboard() },
        )
        FreshCookPersonalRecipeRow(
            name = "Паста с грибами",
            description = "В избранном · 25 минут",
            imageRes = R.drawable.img_pasta_mushrooms,
            onClick = { dismissKeyboard() },
        )

        GallerySectionTitle("Редактирование рецепта: элементы формы")
        FreshCookRecipePhotoField(
            caption = "Простой домашний ужин",
            imageRes = R.drawable.img_pasta_mushrooms,
            onClick = { dismissKeyboard() },
        )
        FreshCookTextField(
            value = recipeTitle,
            onValueChange = { recipeTitle = it },
            label = "Название блюда",
        )
        FreshCookTextField(
            value = recipeTime,
            onValueChange = { recipeTime = it },
            label = "Время приготовления (мин)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        demoIngredients.forEach { ingredient ->
            key(ingredient.id) {
                FreshCookIngredientInputRow(
                    name = ingredient.name,
                    onNameChange = { updated ->
                        val index = demoIngredients.indexOfFirst { it.id == ingredient.id }
                        if (index >= 0) demoIngredients[index] = ingredient.copy(name = updated)
                    },
                    quantity = ingredient.quantity,
                    onQuantityChange = { updated ->
                        val index = demoIngredients.indexOfFirst { it.id == ingredient.id }
                        if (index >= 0) demoIngredients[index] = ingredient.copy(quantity = updated)
                    },
                    unit = ingredient.unit,
                    onUnitChange = { updated ->
                        val index = demoIngredients.indexOfFirst { it.id == ingredient.id }
                        if (index >= 0) demoIngredients[index] = ingredient.copy(unit = updated)
                    },
                    onRemove = {
                        dismissKeyboard()
                        demoIngredients.removeAll { it.id == ingredient.id }
                    },
                )
            }
        }
        FreshCookActionRow(
            text = "Добавить ингредиент",
            iconRes = R.drawable.ic_plus,
            onClick = {
                dismissKeyboard()
                demoIngredients.add(GalleryIngredient(nextIngredientId++, "", "", "г"))
            },
        )
        Text(
            text = "Способ приготовления",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        recipeSteps.forEachIndexed { index, step ->
            key(step.id) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Шаг ${index + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(
                            onClick = {
                                dismissKeyboard()
                                recipeSteps.removeAll { it.id == step.id }
                            },
                        ) {
                            Text("Удалить шаг", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedTextField(
                        value = step.description,
                        onValueChange = { description ->
                            val stepIndex = recipeSteps.indexOfFirst { it.id == step.id }
                            if (stepIndex != -1) {
                                recipeSteps[stepIndex] = step.copy(description = description)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Опишите действие") },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        shape = RoundedCornerShape(12.dp),
                        minLines = 1,
                        maxLines = 4,
                    )
                }
            }
        }
        FreshCookActionRow(
            text = "Добавить шаг",
            iconRes = R.drawable.ic_plus,
            onClick = {
                dismissKeyboard()
                recipeSteps.add(GalleryRecipeStep(nextStepId++, ""))
            },
        )
        FreshCookButton(text = "Сохранить рецепт", onClick = { dismissKeyboard() }, modifier = Modifier.fillMaxWidth())

        GallerySectionTitle("Статусы")
        FreshCookStatusBadge(FreshnessStatus.FRESH)
        FreshCookStatusBadge(FreshnessStatus.EXPIRING)
        FreshCookStatusBadge(FreshnessStatus.EXPIRED)
        FreshCookStatusBadge(FreshnessStatus.UNKNOWN)

        GallerySectionTitle("Экраны состояний")
        FreshCookStatePanel(FreshCookScreenState.EMPTY)
        FreshCookStatePanel(FreshCookScreenState.OFFLINE)
        FreshCookStatePanel(FreshCookScreenState.ERROR)
        FreshCookStatePanel(FreshCookScreenState.NO_CAMERA)
    }
}

/** Только данные интерактивного примера в галерее, не доменная модель рецепта. */
private data class GalleryIngredient(
    val id: Int,
    val name: String,
    val quantity: String,
    val unit: String,
)

/** Recipe step model used in the component gallery. */
private data class GalleryRecipeStep(
    val id: Int,
    val description: String,
)

@Composable
private fun GallerySectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium)
}

@Preview(name = "Component Gallery – Light", showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun ComponentGalleryLightPreview() {
    FreshCookComponentGalleryDemo(startInDarkTheme = false)
}

@Preview(name = "Component Gallery – Dark", showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun ComponentGalleryDarkPreview() {
    FreshCookComponentGalleryDemo(startInDarkTheme = true)
}
