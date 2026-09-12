package root

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import auth.AuthComponent
import auth.AuthRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.decompose.router.stack.*
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import components.SplashScreenComponent
import favorites.FavoritesComponent
import feedback.presentation.FeedbackComponent
import home.HomeComponent
import kotlinx.serialization.Serializable
import message.di.createMessageComponent
import message.presentation.MessageComponent
import onboarding.OnboardingComponent
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import purchases.PaywallComponent
import remoteconfig.RemoteConfigManager
import review.ReviewComponent
import search.SearchComponent
import settings.ManageAccountComponent
import settings.NotificationsComponent
import settings.SettingsComponent
import update.UpdateComponent
import utils.ComponentFactory
import utils.Logger
import utils.componentScope
import utils.safeLaunch
import word.WordDetailsComponent
import kotlin.reflect.KClass

interface RootComponent {
    /**
     * The stack of child components.
     */
    val childStack: Value<ChildStack<*, Child>>
    val rootState: Value<RootState>
    val messageComponent: MessageComponent
    val updateComponent: UpdateComponent
    val reviewComponent: ReviewComponent
    val analytics: AnalyticsTracker

    /**
     * A/B variant toggle for the Home/Search V2 UI. Read once from Remote Config
     * at app start and kept stable across the session to avoid mid-session
     * variant swaps. `false` = V1 control, `true` = V2 treatment.
     */
    val isHomeSearchV2Enabled: Boolean

    fun openHome()

    fun openFavorites()

    fun openSettings()

    fun onChildComponentChanged(child: Child)

    sealed class Child(val bottomBarName: String? = null) {
        data class Home(val component: HomeComponent) : Child(TAG) {
            companion object {
                const val TAG = "Home"
            }
        }

        data class Favorites(val component: FavoritesComponent) : Child(TAG) {
            companion object {
                const val TAG = "Favorites"
            }
        }

        data class Settings(val component: SettingsComponent) : Child(TAG) {
            companion object {
                const val TAG = "Settings"
            }
        }

        data class Search(val component: SearchComponent) : Child()

        data class WordDetails(val component: WordDetailsComponent) : Child()

        data class Auth(val component: AuthComponent) : Child()

        data class Paywall(val component: PaywallComponent) : Child()

        data class Notifications(val component: NotificationsComponent) : Child()

        data class ManageAccount(val component: ManageAccountComponent) : Child()

        data class SplashScreen(val component: SplashScreenComponent) : Child()

        data class Onboarding(val component: OnboardingComponent) : Child()

        data class Feedback(val component: FeedbackComponent) : Child()
    }


    data class RootState(
        val bottomElements: List<BottomBarElement>,
        val isBottomBarEnabled: Boolean
    )
}

class DefaultRootComponent(
    componentContext: ComponentContext,
    private val componentFactory: ComponentFactory,
    override val analytics: AnalyticsTracker
) : RootComponent, ComponentContext by componentContext, KoinComponent {
    override val messageComponent: MessageComponent =
        componentFactory.createMessageComponent(componentContext.childContext("MessageComponent"))
    override val updateComponent: UpdateComponent =
        componentFactory.createUpdateComponent(componentContext.childContext("UpdateComponent"))
    override val reviewComponent: ReviewComponent =
        componentFactory.createReviewComponent(componentContext.childContext("ReviewComponent"))

    private val navigation = StackNavigation<Config>()
    private val authRepository: AuthRepository by lazy { get() }
    private val remoteConfigManager: RemoteConfigManager by lazy { get() }

    override val isHomeSearchV2Enabled: Boolean by lazy { true }//remoteConfigManager.isHomeSearchV2Enabled() }

    init {
        // Track app open event
        AnalyticsEvents.trackAppOpen(analytics)

        // Latches `isHomeSearchV2Enabled` for the rest of the session so variant
        // assignment stays stable even if Remote Config activates mid-session.
        AnalyticsEvents.setHomeUiVariant(
            analytics = analytics,
            variant = if (isHomeSearchV2Enabled) AnalyticsEvents.HOME_UI_VARIANT_V2
            else AnalyticsEvents.HOME_UI_VARIANT_V1,
        )

        reviewComponent.onAppLaunched()

        componentScope.safeLaunch {
            authRepository.syncFCMToken()
        }
    }

    override val rootState: MutableValue<RootComponent.RootState> = MutableValue(
        RootComponent.RootState(
            listOf(
                BottomBarElement(RootComponent.Child.Home.TAG, ::openHome, true),
                BottomBarElement(RootComponent.Child.Favorites.TAG, ::openFavorites, false),
                BottomBarElement(RootComponent.Child.Settings.TAG, ::openSettings, false),
            ),
            false
        )
    )

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.SplashScreen,
        handleBackButton = true,
        childFactory = ::createChild
    )

    override fun openHome() {
        navigation.bringToFront(Config.Home)
    }

    override fun openFavorites() {
        notifyHomeComponentNavigatingAway()
        navigation.bringToFront(Config.Favorites)
    }

    override fun openSettings() {
        notifyHomeComponentNavigatingAway()
        navigation.bringToFront(Config.Settings)
    }

    /**
     * Notifies HomeComponent that user is navigating away via bottom navigation.
     * This prevents false "home_screen_abandoned" events from being tracked.
     */
    private fun notifyHomeComponentNavigatingAway() {
        val activeChild = childStack.value.active.instance
        if (activeChild is RootComponent.Child.Home) {
            activeChild.component.onNavigatingAway()
        }
    }


    private fun updateBottomBarSelectedElement(name: String): MutableList<BottomBarElement> {
        val updatedBottomElements = mutableListOf<BottomBarElement>()
        rootState.value.bottomElements.forEach {
            updatedBottomElements.add(it.copy(isSelected = it.name == name))
        }
        return updatedBottomElements
    }

    override fun onChildComponentChanged(child: RootComponent.Child) {
        val bottomBarName = child.bottomBarName

        val elements = if (bottomBarName == null) {
            rootState.value.bottomElements
        } else {
            updateBottomBarSelectedElement(bottomBarName)
        }

        rootState.update {
            val isVisible = shouldShowBottomBarForChild(child)
            Logger.d("bottom bar visibility: $isVisible")
            it.copy(isBottomBarEnabled = isVisible, bottomElements = elements)
        }

        // Trigger review prompt for Favorites or Settings navigation
        when (child) {
            is RootComponent.Child.Favorites -> {
                reviewComponent.onNavigationToTarget("favorites")
            }

            is RootComponent.Child.Settings -> {
                reviewComponent.onNavigationToTarget("settings")
            }

            else -> { /* No review prompt for other screens */
            }
        }
    }

    private val componentsWithBottomBar = listOf<KClass<out RootComponent.Child>>(
        RootComponent.Child.Home::class,
        RootComponent.Child.Settings::class,
        RootComponent.Child.Favorites::class,
        RootComponent.Child.Search::class,
    )

    private fun shouldShowBottomBarForChild(child: RootComponent.Child): Boolean =
        componentsWithBottomBar.contains(child::class)

    private fun createChild(
        config: Config,
        componentContext: ComponentContext
    ): RootComponent.Child = when (config) {
        Config.Favorites -> RootComponent.Child.Favorites(
            componentFactory.createFavoritesComponent(
                componentContext,
                ::onFavouritesOutput
            )
        )

        Config.Home -> RootComponent.Child.Home(
            componentFactory.createHomeComponent(
                componentContext = componentContext,
                onOutput = ::onHomeOutput
            )
        )

        Config.Settings -> RootComponent.Child.Settings(
            componentFactory.createSettingsComponent(
                componentContext = componentContext,
                onOutput = ::onSettingsOutput
            )
        )

        is Config.Search -> RootComponent.Child.Search(
            componentFactory.createSearchComponent(
                componentContext = componentContext,
                reviewComponent = reviewComponent,
                initialQuery = config.initialQuery,
                initialSearchSource = config.initialSearchSource,
                onOutput = ::onSearchOutput
            )
        )

        is Config.WordDetails -> RootComponent.Child.WordDetails(
            componentFactory.createWordDetailsComponent(
                componentContext = componentContext,
                word = config.word,
                fromLocal = config.fromLocal,
                searchSource = config.searchSource,
                reviewComponent = reviewComponent,
                onOutput = ::onWordDetailsOutput
            )
        )

        Config.Notifications -> RootComponent.Child.Notifications(
            componentFactory.createNotificationsComponent(
                componentContext = componentContext,
                onOutput = ::onNotificationsOutput
            )
        )

        Config.ManageAccount -> RootComponent.Child.ManageAccount(
            componentFactory.createManageAccountComponent(
                componentContext = componentContext,
                onOutput = ::onManageAccountOutput
            )
        )

        Config.Auth -> RootComponent.Child.Auth(
            componentFactory.createAuthComponent(
                componentContext = componentContext,
                onOutput = ::onAuthOutput
            )
        )

        Config.Paywall -> RootComponent.Child.Paywall(
            componentFactory.createPaywallComponent(
                componentContext = componentContext,
                onOutput = ::onPaywallOutput
            )
        )

        Config.SplashScreen -> RootComponent.Child.SplashScreen(
            componentFactory.createSplashScreenComponent(
                componentContext = componentContext,
                onOutput = ::onSplashScreenOutput
            )
        )

        Config.Onboarding -> RootComponent.Child.Onboarding(
            componentFactory.createOnboardingComponent(
                componentContext = componentContext,
                onOutput = ::onOnboardingOutput
            )
        )

        Config.Feedback -> RootComponent.Child.Feedback(
            componentFactory.createFeedbackComponent(
                componentContext = componentContext,
                onOutput = ::onFeedbackOutput
            )
        )
    }

    private fun onFeedbackOutput(output: FeedbackComponent.Output) {
        when (output) {
            FeedbackComponent.Output.NavigateBack -> navigation.pop()
        }
    }

    private fun onAuthOutput(output: AuthComponent.Output) {
        when (output) {
            AuthComponent.Output.OnBackPressed -> navigation.pop()
            AuthComponent.Output.OnLoginFinished -> navigation.pop()
        }
    }

    private fun onSettingsOutput(output: SettingsComponent.Output) {
        when (output) {
            SettingsComponent.Output.NavigateToManageAccount -> navigation.pushToFront(Config.ManageAccount)
            SettingsComponent.Output.OnUpgradeToPremiumClicked -> navigation.pushToFront(Config.Paywall)
            SettingsComponent.Output.NavigateToNotifications -> navigation.pushToFront(Config.Notifications)
            SettingsComponent.Output.OnAuthClicked -> navigation.pushToFront(Config.Auth)
            SettingsComponent.Output.OnNotificationClicked -> navigation.pushToFront(Config.Notifications)
            SettingsComponent.Output.OnFeedbackClicked -> navigation.pushToFront(Config.Feedback)
        }
    }

    private fun onHomeOutput(output: HomeComponent.Output) {
        when (output) {
            is HomeComponent.Output.Search -> navigation.pushToFront(
                Config.Search(initialQuery = output.query, initialSearchSource = output.source)
            )

            is HomeComponent.Output.WordDetails -> navigation.pushToFront(
                Config.WordDetails(word = output.word, searchSource = output.searchSource)
            )

            HomeComponent.Output.ShowPaywall -> navigation.pushToFront(Config.Paywall)
        }
    }

    private fun onSearchOutput(output: SearchComponent.Output) {
        when (output) {
            is SearchComponent.Output.OnClickOnSearchResult -> navigation.pushToFront(
                Config.WordDetails(
                    word = output.word,
                    searchSource = HomeComponent.SEARCH_SOURCE_SEARCH_BAR,
                )
            )

            SearchComponent.Output.OnBackButtonClicked -> navigation.pop()
        }
    }

    private fun onFavouritesOutput(output: FavoritesComponent.Output) {
        when (output) {
            FavoritesComponent.Output.OnSearchClicked -> navigation.pushToFront(Config.Search())
            is FavoritesComponent.Output.OnWordClicked -> navigation.pushToFront(
                Config.WordDetails(
                    word = output.word,
                    fromLocal = output.fromLocal,
                    searchSource = "favorites"
                )
            )

            FavoritesComponent.Output.OnBackPressed -> navigation.pop()
        }
    }

    private fun onWordDetailsOutput(output: WordDetailsComponent.Output) {
        when (output) {
            WordDetailsComponent.Output.OnSearchClicked -> navigation.pushToFront(Config.Search())
            WordDetailsComponent.Output.OnBackPressed -> navigation.pop()
            is WordDetailsComponent.Output.OnWordClicked -> navigation.pushToFront(
                Config.WordDetails(
                    word = output.word,
                    searchSource = "word_details"
                )
            )

            WordDetailsComponent.Output.ShowPaywall -> navigation.pushToFront(Config.Paywall)
        }
    }

    private fun onPaywallOutput(output: PaywallComponent.Output) {
        when (output) {
            PaywallComponent.Output.Dismissed -> navigation.pop()
            is PaywallComponent.Output.PurchaseCompleted -> {
                navigation.pop()
                // Could trigger a subscription status refresh here if needed
            }
        }
    }

    private fun onNotificationsOutput(output: NotificationsComponent.Output) {
        when (output) {
            NotificationsComponent.Output.OnBackClicked -> navigation.pop()
        }
    }

    private fun onManageAccountOutput(output: ManageAccountComponent.Output) {
        when (output) {
            ManageAccountComponent.Output.OnBackClicked -> navigation.pop()
            ManageAccountComponent.Output.OnAccountDeleted -> {
                navigation.pop()
            }
        }
    }

    private fun onSplashScreenOutput(output: SplashScreenComponent.Output) {
        when (output) {
            SplashScreenComponent.Output.NavigateToHome -> {
                navigation.replaceAll(Config.Home)
            }

            SplashScreenComponent.Output.NavigateToOnboarding -> {
                navigation.replaceAll(Config.Onboarding)
            }

            SplashScreenComponent.Output.OpenAppStore -> {
                // App store opening is handled within the component
            }
        }
    }

    private fun onOnboardingOutput(output: OnboardingComponent.Output) {
        when (output) {
            OnboardingComponent.Output.OnboardingCompleted,
            OnboardingComponent.Output.OnboardingSkipped -> {
                navigation.replaceAll(Config.Home)
            }
        }
    }


    @Serializable
    private sealed class Config {
        @Serializable
        data object Home : Config()

        @Serializable
        data object Favorites : Config()

        @Serializable
        data object Settings : Config()

        @Serializable
        data class Search(
            val initialQuery: String = "",
            val initialSearchSource: String = HomeComponent.SEARCH_SOURCE_SEARCH_BAR,
        ) : Config()

        @Serializable
        data class WordDetails(
            val word: String,
            val fromLocal: Boolean = false,
            val searchSource: String = "unknown"
        ) : Config()

        @Serializable
        data object Auth : Config()

        @Serializable
        data object Paywall : Config()

        @Serializable
        data object Notifications : Config()

        @Serializable
        data object ManageAccount : Config()

        @Serializable
        data object SplashScreen : Config()

        @Serializable
        data object Onboarding : Config()

        @Serializable
        data object Feedback : Config()
    }
}
