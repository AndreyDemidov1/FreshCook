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

/** Hilt providers constructing domain use cases from their dependencies. */
@Module
@InstallIn(SingletonComponent::class)
object PresentationUseCasesModule {
    /** Provides lookup product for dependency injection. */
    @Provides fun provideLookupProduct(repository: ProductRepository) = LookupProductUseCase(repository)

    /** Provides create personal recipe for dependency injection. */
    @Provides fun provideCreatePersonalRecipe(repository: RecipeRepository) = CreatePersonalRecipeUseCase(repository)

    /** Provides delete personal recipe for dependency injection. */
    @Provides fun provideDeletePersonalRecipe(repository: RecipeRepository) = DeletePersonalRecipeUseCase(repository)

    /** Provides edit product stock for dependency injection. */
    @Provides fun provideEditProductStock(
        writer: ProductStockWriter,
        validator: ValidateProductInputUseCase,
    ) = EditProductStockUseCase(writer, validator)

    /** Provides delete product stock for dependency injection. */
    @Provides fun provideDeleteProductStock(writer: ProductStockWriter) = DeleteProductStockUseCase(writer)

    /** Provides observe profile avatar for dependency injection. */
    @Provides fun provideObserveProfileAvatar(repository: ProfileAvatarRepository) = ObserveProfileAvatarUseCase(repository)

    /** Provides save profile avatar for dependency injection. */
    @Provides fun provideSaveProfileAvatar(repository: ProfileAvatarRepository) = SaveProfileAvatarUseCase(repository)

    /** Provides observe current user for dependency injection. */
    @Provides fun provideObserveCurrentUser(repository: AuthRepository) = ObserveCurrentUserUseCase(repository)

    /** Provides restore session for dependency injection. */
    @Provides fun provideRestoreSession(repository: AuthRepository) = RestoreSessionUseCase(repository)

    /** Provides sign out for dependency injection. */
    @Provides fun provideSignOut(repository: AuthRepository) = SignOutUseCase(repository)

    /** Provides delete account for dependency injection. */
    @Provides fun provideDeleteAccount(repository: AuthRepository) = DeleteAccountUseCase(repository)

    /** Provides lookup with session for dependency injection. */
    @Provides fun provideLookupWithSession(
        lookup: LookupProductUseCase,
        auth: AuthRepository,
    ) = LookupProductWithSessionUseCase(lookup, auth)

    /** Provides verify email code for dependency injection. */
    @Provides fun provideVerifyEmailCode(
        repository: EmailAuthRepository,
        validator: ValidateAuthUseCase,
    ) = VerifyEmailCodeUseCase(repository, validator)

    /** Provides change password from email for dependency injection. */
    @Provides fun provideChangePasswordFromEmail(
        repository: EmailAuthRepository,
        validator: ValidateAuthUseCase,
    ) = ChangePasswordFromEmailUseCase(repository, validator)

    /** Provides resend confirmation for dependency injection. */
    @Provides fun provideResendConfirmation(
        repository: EmailAuthRepository,
        validator: ValidateAuthUseCase,
    ) = ResendConfirmationUseCase(repository, validator)

    /** Provides auth validator for dependency injection. */
    @Provides fun provideAuthValidator() = ValidateAuthUseCase()

    /** Provides product validator for dependency injection. */
    @Provides fun provideProductValidator() = ValidateProductInputUseCase()

    /** Provides sign in for dependency injection. */
    @Provides fun provideSignIn(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = SignInUseCase(repository, validator)

    /** Provides register for dependency injection. */
    @Provides fun provideRegister(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = RegisterUseCase(repository, validator)

    /** Provides reset password for dependency injection. */
    @Provides fun provideResetPassword(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = ResetPasswordUseCase(repository, validator)

    /** Provides profile update for dependency injection. */
    @Provides fun provideProfileUpdate(
        repository: AuthRepository,
        validator: ValidateAuthUseCase,
    ) = UpdateProfileNameUseCase(repository, validator)

    /** Provides create product for dependency injection. */
    @Provides fun provideCreateProduct(
        writer: ProductStockWriter,
        validator: ValidateProductInputUseCase,
    ) = CreateProductWithStockUseCase(writer, validator)

    /** Provides observe plan for dependency injection. */
    @Provides fun provideObservePlan(repository: MealPlanRepository) = ObserveMealPlanUseCase(repository)

    /** Provides get planned portions for dependency injection. */
    @Provides fun provideGetPlannedPortions(repository: MealPlanRepository) = GetPlannedPortionsUseCase(repository)

    /** Provides remove from plan for dependency injection. */
    @Provides fun provideRemoveFromPlan(repository: MealPlanRepository) = RemoveFromMealPlanUseCase(repository)

    /** Provides expiring products for dependency injection. */
    @Provides fun provideExpiringProducts(repository: StockRepository) = GetExpiringProductsUseCase(repository)

    /** Provides notifications for dependency injection. */
    @Provides fun provideNotifications(repository: SettingsRepository) = SetExpiryNotificationsUseCase(repository)

    /** Provides observe stock entries for dependency injection. */
    @Provides
    fun provideObserveStockEntries(repository: StockRepository) = ObserveStockEntriesUseCase(repository)

    /** Provides observe settings for dependency injection. */
    @Provides
    fun provideObserveSettings(repository: SettingsRepository) = ObserveUserSettingsUseCase(repository)

    /** Provides set theme mode for dependency injection. */
    @Provides
    fun provideSetThemeMode(repository: SettingsRepository) = SetThemeModeUseCase(repository)

    /** Provides get saved recipes for dependency injection. */
    @Provides
    fun provideGetSavedRecipes(repository: RecipeRepository) = GetSavedRecipesUseCase(repository)

    /** Provides search recipes for dependency injection. */
    @Provides
    fun provideSearchRecipes(repository: RecipeRepository) = SearchRecipesUseCase(repository)

    /** Provides get recipe details for dependency injection. */
    @Provides
    fun provideGetRecipeDetails(repository: RecipeRepository) = GetRecipeDetailsUseCase(repository)

    /** Provides select recipe for dependency injection. */
    @Provides
    fun provideSelectRecipe(
        plan: MealPlanRepository,
        details: GetRecipeDetailsUseCase,
    ) = SelectRecipeUseCase(plan, details)

    /** Provides observe shopping items for dependency injection. */
    @Provides
    fun provideObserveShoppingItems(repository: ShoppingRepository) = ObserveShoppingItemsUseCase(repository)

    /** Provides manage shopping items for dependency injection. */
    @Provides
    fun provideManageShoppingItems(repository: ShoppingRepository) = ManageManualShoppingItemUseCase(repository)

    /** Provides set shopping item checked for dependency injection. */
    @Provides
    fun provideSetShoppingItemChecked(repository: ShoppingRepository) = SetShoppingItemCheckedUseCase(repository)

    /** Provides calculate missing for dependency injection. */
    @Provides
    fun provideCalculateMissing(
        plan: MealPlanRepository,
        details: GetRecipeDetailsUseCase,
        stock: StockRepository,
    ) = CalculateMissingIngredientsUseCase(plan, details, stock)

    /** Provides generate shopping for dependency injection. */
    @Provides
    fun provideGenerateShopping(
        calculate: CalculateMissingIngredientsUseCase,
        shopping: ShoppingRepository,
    ) = GenerateShoppingListUseCase(calculate, shopping)
}
