package com.example.freshcook.di

import com.example.freshcook.domain.repository.AuthRepository
import com.example.freshcook.domain.repository.EmailAuthRepository
import com.example.freshcook.domain.repository.MealPlanRepository
import com.example.freshcook.domain.repository.ProductRepository
import com.example.freshcook.domain.repository.ProductStockWriter
import com.example.freshcook.domain.repository.ProfileAvatarRepository
import com.example.freshcook.domain.repository.RecipeRepository
import com.example.freshcook.domain.repository.SettingsRepository
import com.example.freshcook.domain.repository.ShoppingRepository
import com.example.freshcook.domain.repository.StockRepository
import com.example.freshcook.domain.usecase.CalculateMissingIngredientsUseCase
import com.example.freshcook.domain.usecase.ChangePasswordFromEmailUseCase
import com.example.freshcook.domain.usecase.CreatePersonalRecipeUseCase
import com.example.freshcook.domain.usecase.CreateProductWithStockUseCase
import com.example.freshcook.domain.usecase.DeleteAccountUseCase
import com.example.freshcook.domain.usecase.DeletePersonalRecipeUseCase
import com.example.freshcook.domain.usecase.DeleteProductStockUseCase
import com.example.freshcook.domain.usecase.EditProductStockUseCase
import com.example.freshcook.domain.usecase.GenerateShoppingListUseCase
import com.example.freshcook.domain.usecase.GetExpiringProductsUseCase
import com.example.freshcook.domain.usecase.GetPlannedPortionsUseCase
import com.example.freshcook.domain.usecase.GetRecipeDetailsUseCase
import com.example.freshcook.domain.usecase.GetSavedRecipesUseCase
import com.example.freshcook.domain.usecase.LookupProductUseCase
import com.example.freshcook.domain.usecase.LookupProductWithSessionUseCase
import com.example.freshcook.domain.usecase.ManageManualShoppingItemUseCase
import com.example.freshcook.domain.usecase.ObserveCurrentUserUseCase
import com.example.freshcook.domain.usecase.ObserveMealPlanUseCase
import com.example.freshcook.domain.usecase.ObserveProfileAvatarUseCase
import com.example.freshcook.domain.usecase.ObserveShoppingItemsUseCase
import com.example.freshcook.domain.usecase.ObserveStockEntriesUseCase
import com.example.freshcook.domain.usecase.ObserveUserSettingsUseCase
import com.example.freshcook.domain.usecase.RegisterUseCase
import com.example.freshcook.domain.usecase.RemoveFromMealPlanUseCase
import com.example.freshcook.domain.usecase.ResendConfirmationUseCase
import com.example.freshcook.domain.usecase.ResetPasswordUseCase
import com.example.freshcook.domain.usecase.RestoreSessionUseCase
import com.example.freshcook.domain.usecase.SaveProfileAvatarUseCase
import com.example.freshcook.domain.usecase.SearchRecipesUseCase
import com.example.freshcook.domain.usecase.SelectRecipeUseCase
import com.example.freshcook.domain.usecase.SetExpiryNotificationsUseCase
import com.example.freshcook.domain.usecase.SetShoppingItemCheckedUseCase
import com.example.freshcook.domain.usecase.SetThemeModeUseCase
import com.example.freshcook.domain.usecase.SignInUseCase
import com.example.freshcook.domain.usecase.SignOutUseCase
import com.example.freshcook.domain.usecase.UpdateProfileNameUseCase
import com.example.freshcook.domain.usecase.ValidateAuthUseCase
import com.example.freshcook.domain.usecase.ValidateProductInputUseCase
import com.example.freshcook.domain.usecase.VerifyEmailCodeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PresentationUseCasesModule {
    @Provides fun provideLookupProduct(repository: ProductRepository) = LookupProductUseCase(repository)

    @Provides fun provideCreatePersonalRecipe(repository: RecipeRepository) = CreatePersonalRecipeUseCase(repository)

    @Provides fun provideDeletePersonalRecipe(repository: RecipeRepository) = DeletePersonalRecipeUseCase(repository)

    @Provides fun provideEditProductStock(
        writer: ProductStockWriter,
        validator: ValidateProductInputUseCase,
    ) = EditProductStockUseCase(writer, validator)

    @Provides fun provideDeleteProductStock(writer: ProductStockWriter) = DeleteProductStockUseCase(writer)

    @Provides fun provideObserveProfileAvatar(repository: ProfileAvatarRepository) = ObserveProfileAvatarUseCase(repository)

    @Provides fun provideSaveProfileAvatar(repository: ProfileAvatarRepository) = SaveProfileAvatarUseCase(repository)

    @Provides fun provideObserveCurrentUser(repository: AuthRepository) = ObserveCurrentUserUseCase(repository)

    @Provides fun provideRestoreSession(repository: AuthRepository) = RestoreSessionUseCase(repository)

    @Provides fun provideSignOut(repository: AuthRepository) = SignOutUseCase(repository)

    @Provides fun provideDeleteAccount(repository: AuthRepository) = DeleteAccountUseCase(repository)

    @Provides fun provideLookupWithSession(
        lookup: LookupProductUseCase,
        auth: AuthRepository,
    ) = LookupProductWithSessionUseCase(lookup, auth)

    @Provides fun provideVerifyEmailCode(
        repository: EmailAuthRepository,
        validator: ValidateAuthUseCase,
    ) = VerifyEmailCodeUseCase(repository, validator)

    @Provides fun provideChangePasswordFromEmail(
        repository: EmailAuthRepository,
        validator: ValidateAuthUseCase,
    ) = ChangePasswordFromEmailUseCase(repository, validator)

    @Provides fun provideResendConfirmation(
        repository: EmailAuthRepository,
        validator: ValidateAuthUseCase,
    ) = ResendConfirmationUseCase(repository, validator)

    @Provides fun provideAuthValidator() = ValidateAuthUseCase()

    @Provides fun provideProductValidator() = ValidateProductInputUseCase()

    @Provides fun provideSignIn(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = SignInUseCase(repository, validator)

    @Provides fun provideRegister(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = RegisterUseCase(repository, validator)

    @Provides fun provideResetPassword(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = ResetPasswordUseCase(repository, validator)

    @Provides fun provideProfileUpdate(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = UpdateProfileNameUseCase(repository, validator)

    @Provides fun provideCreateProduct(
        writer: ProductStockWriter,
        validator: ValidateProductInputUseCase,
    ) = CreateProductWithStockUseCase(writer, validator)

    @Provides fun provideObservePlan(repository: MealPlanRepository) = ObserveMealPlanUseCase(repository)

    @Provides fun provideGetPlannedPortions(repository: MealPlanRepository) = GetPlannedPortionsUseCase(repository)

    @Provides fun provideRemoveFromPlan(repository: MealPlanRepository) = RemoveFromMealPlanUseCase(repository)

    @Provides fun provideExpiringProducts(repository: StockRepository) = GetExpiringProductsUseCase(repository)

    @Provides fun provideNotifications(repository: SettingsRepository) = SetExpiryNotificationsUseCase(repository)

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
