package utils

import analytics.ComposedAnalyticsTrackerQualifier
import audio.DefaultMediaPlayerComponent
import audio.MediaPlayerComponent
import auth.AuthComponent
import auth.DefaultAuthComponent
import com.arkivanov.decompose.ComponentContext
import favorites.DefaultFavoritesComponent
import favorites.FavoritesComponent
import feedback.presentation.DefaultFeedbackComponent
import feedback.presentation.FeedbackComponent
import home.DefaultHomeComponent
import home.HomeComponent
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import purchases.DefaultPaywallComponent
import purchases.PaywallComponent
import search.DefaultSearchComponent
import search.SearchComponent
import settings.DefaultManageAccountComponent
import settings.DefaultNotificationsComponent
import settings.DefaultSettingsComponent
import settings.ManageAccountComponent
import settings.NotificationsComponent
import settings.SettingsComponent
import update.DefaultUpdateComponent
import update.UpdateComponent
import review.DefaultReviewComponent
import review.ReviewComponent
import word.DefaultWordDetailsComponent
import word.WordDetailsComponent
import components.DefaultSplashScreenComponent
import components.SplashScreenComponent
import onboarding.DefaultOnboardingComponent
import onboarding.OnboardingComponent
import onboarding.steps.*

class ComponentFactory : KoinComponent {

    fun createHomeComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<HomeComponent.Output>
    ): HomeComponent = DefaultHomeComponent(
        componentContext = componentContext,
        dictionaryRepository = get(),
        subscriptionManager = get(),
        errorHandler = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        onOutput = onOutput
    )

    fun createSettingsComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<SettingsComponent.Output>
    ): SettingsComponent = DefaultSettingsComponent(
        componentContext = componentContext,
        platformInteractionRepository = get(),
        settingsRepository = get(),
        authRepository = get(),
        subscriptionManager = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        appInfoProvider = get(),
        onOutput = onOutput
    )

    fun createFavoritesComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<FavoritesComponent.Output>
    ): FavoritesComponent = DefaultFavoritesComponent(
        componentContext = componentContext,
        dictionaryRepository = get(),
        mediaController = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        onOutput = onOutput
    )

    fun createSearchComponent(
        componentContext: ComponentContext,
        reviewComponent: ReviewComponent,
        initialQuery: String = "",
        initialSearchSource: String = HomeComponent.SEARCH_SOURCE_SEARCH_BAR,
        onOutput: OnOutput<SearchComponent.Output>
    ): SearchComponent = DefaultSearchComponent(
        componentContext = componentContext,
        dictionaryRepository = get(),
        mediaController = get(),
        errorHandler = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        searchPreferences = get(),
        reviewManager = get(),
        reviewComponent = reviewComponent,
        settingsRepository = get(),
        initialQuery = initialQuery,
        initialSearchSource = initialSearchSource,
        onOutput = onOutput
    )

    fun createWordDetailsComponent(
        componentContext: ComponentContext,
        word: String,
        fromLocal: Boolean = false,
        searchSource: String = "unknown",
        reviewComponent: ReviewComponent,
        onOutput: OnOutput<WordDetailsComponent.Output>
    ): WordDetailsComponent = DefaultWordDetailsComponent(
        componentContext = componentContext,
        dictionaryRepository = get(),
        word = word,
        fromLocal = fromLocal,
        searchSource = searchSource,
        mediaController = get(),
        subscriptionManager = get(),
        errorHandler = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        reviewManager = get(),
        reviewComponent = reviewComponent,
        settingsRepository = get(),
        onOutput = onOutput
    )

    fun createMediaPlayerComponent(
        componentContext: ComponentContext,
    ): MediaPlayerComponent = DefaultMediaPlayerComponent(
        componentContext = componentContext,
        mediaController = get()
    )

    fun createAuthComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<AuthComponent.Output>
    ): AuthComponent = DefaultAuthComponent(
        componentContext = componentContext,
        authRepository = get(),
        googleAuthUiProvider = get(),
        platformSettingsHandler = get(),
        errorHandler = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        onOutput = onOutput
    )

    fun createPaywallComponent(
        componentContext: ComponentContext,
        onOutput: (PaywallComponent.Output) -> Unit
    ): PaywallComponent = DefaultPaywallComponent(
        componentContext = componentContext,
        subscriptionManager = get(),
        errorHandler = get(),
        onOutput = onOutput
    )

    fun createNotificationsComponent(
        componentContext: ComponentContext,
        onOutput: (NotificationsComponent.Output) -> Unit
    ): NotificationsComponent = DefaultNotificationsComponent(
        componentContext = componentContext,
        settingsRepository = get(),
        notificationTopicManager = get(),
        errorHandler = get(),
        permissionHandler = get(),
        onBack = { onOutput(NotificationsComponent.Output.OnBackClicked) }
    )

    fun createManageAccountComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<ManageAccountComponent.Output>
    ): ManageAccountComponent = DefaultManageAccountComponent(
        componentContext = componentContext,
        authRepository = get(),
        onOutput = onOutput
    )

    fun createUpdateComponent(
        componentContext: ComponentContext
    ): UpdateComponent = DefaultUpdateComponent(
        componentContext = componentContext,
        updateManager = get(),
        remoteConfigManager = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        errorHandler = get()
    )

    fun createReviewComponent(
        componentContext: ComponentContext
    ): ReviewComponent = DefaultReviewComponent(
        componentContext = componentContext,
        appReviewManager = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier)
    )

    fun createSplashScreenComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<SplashScreenComponent.Output>
    ): SplashScreenComponent = DefaultSplashScreenComponent(
        componentContext = componentContext,
        updateManager = get(),
        settingsRepository = get(),
        errorHandler = get(),
        onOutput = onOutput
    )

    fun createOnboardingComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<OnboardingComponent.Output>
    ): OnboardingComponent = DefaultOnboardingComponent(
        componentContext = componentContext,
        componentFactory = this,
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        settingsRepository = get(),
        errorHandler = get(),
        onOutput = onOutput
    )

    fun createWelcomeStepComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<WelcomeStepComponent.Output>
    ): WelcomeStepComponent = DefaultWelcomeStepComponent(
        componentContext = componentContext,
        onOutput = onOutput
    )

    fun createPermissionsStepComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<PermissionsStepComponent.Output>
    ): PermissionsStepComponent = DefaultPermissionsStepComponent(
        componentContext = componentContext,
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        errorHandler = get(),
        permissionHandler = get(),
        onOutput = onOutput
    )

    fun createFinalStepComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<FinalStepComponent.Output>
    ): FinalStepComponent = DefaultFinalStepComponent(
        componentContext = componentContext,
        onOutput = onOutput
    )

    fun createTrySearchStepComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<TrySearchStepComponent.Output>
    ): TrySearchStepComponent = DefaultTrySearchStepComponent(
        componentContext = componentContext,
        dictionaryRepository = get(),
        analytics = get(qualifier = ComposedAnalyticsTrackerQualifier),
        errorHandler = get(),
        onOutput = onOutput
    )

    fun createFeedbackComponent(
        componentContext: ComponentContext,
        onOutput: (FeedbackComponent.Output) -> Unit
    ): FeedbackComponent = DefaultFeedbackComponent(
        componentContext = componentContext,
        sendFeedbackUseCase = get(),
        onOutput = onOutput
    )
}
