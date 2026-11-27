package com.example.freshcook.di

import com.example.freshcook.domain.repository.MealPlanRepository
import com.example.freshcook.domain.repository.RecipeRepository
import com.example.freshcook.domain.repository.SettingsRepository
import com.example.freshcook.domain.repository.ShoppingRepository
import com.example.freshcook.domain.repository.StockRepository
import com.example.freshcook.domain.usecase.CalculateMissingIngredientsUseCase
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.GetRecipeDetailsUseCase
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.ManageManualShoppingItemUseCase
import com.example.freshcook.domain.usecase.ObserveShoppingItemsUseCase
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import com.example.freshcook.domain.usecase.ObserveUserSettingsUseCase
import com.example.freshcook.domain.usecase.SearchRecipesUseCase
import com.example.freshcook.domain.usecase.SelectRecipeUseCase
import com.example.freshcook.domain.usecase.SetShoppingItemCheckedUseCase
import com.example.freshcook.domain.usecase.SetThemeModeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PresentationUseCasesModule {
    @Provides
    fun provideObserveStockEntries(repository: StockRepository) = ObserveStockEntriesUseCase(repository)

    @Provides
    fun provideObserveSettings(repository: SettingsRepository) = ObserveUserSettingsUseCase(repository)

    @Provides
    fun provideSetThemeMode(repository: SettingsRepository) = SetThemeModeUseCase(repository)

    @Provides
    fun provideGetSavedRecipes(repository: RecipeRepository) = GetSavedRecipesUseCase(repository)

    @Provides
    fun provideSearchRecipes(repository: RecipeRepository) = SearchRecipesUseCase(repository)

    @Provides
    fun provideGetRecipeDetails(repository: RecipeRepository) = GetRecipeDetailsUseCase(repository)

    @Provides
    fun provideSelectRecipe(
        plan: MealPlanRepository,
        details: GetRecipeDetailsUseCase,
    ) = SelectRecipeUseCase(plan, details)

    @Provides
    fun provideObserveShoppingItems(repository: ShoppingRepository) = ObserveShoppingItemsUseCase(repository)

    @Provides
    fun provideManageShoppingItems(repository: ShoppingRepository) = ManageManualShoppingItemUseCase(repository)

    @Provides
    fun provideSetShoppingItemChecked(repository: ShoppingRepository) = SetShoppingItemCheckedUseCase(repository)

    @Provides
    fun provideCalculateMissing(
        plan: MealPlanRepository,
        details: GetRecipeDetailsUseCase,
        stock: StockRepository,
    ) = CalculateMissingIngredientsUseCase(plan, details, stock)

    @Provides
    fun provideGenerateShopping(
        calculate: CalculateMissingIngredientsUseCase,
        shopping: ShoppingRepository,
    ) = GenerateShoppingListUseCase(calculate, shopping)
}
