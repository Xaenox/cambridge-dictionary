package utils

/**
 * Interface for components that provide analytics screen names.
 * Components implementing this interface will automatically have their screen views tracked
 * when they become the active child in navigation.
 */
interface AnalyticsScreenProvider {
    /**
     * Returns the analytics screen name for this component.
     * This name will be used with AnalyticsEvents.trackScreenView()
     */
    fun getScreenName(): String
}