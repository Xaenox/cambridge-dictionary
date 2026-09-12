package localization

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * String descriptor that can wrap either raw strings or string resources.
 * Similar to moko-resources StringDesc.
 *
 * This allows business layer components to work with strings without
 * knowing whether they're localized resources or raw text.
 */
sealed class StringDesc {

    /**
     * Raw string value
     */
    data class Raw(val value: String) : StringDesc()

    /**
     * String resource reference
     */
    data class Resource(val resource: StringResource) : StringDesc()

    /**
     * String resource with format arguments
     */
    data class ResourceFormatted(
        val resource: StringResource,
        val args: List<Any>
    ) : StringDesc()

    /**
     * Plural string resource (for future use)
     */
    data class Plural(
        val resource: StringResource,
        val count: Int,
        val args: List<Any> = emptyList()
    ) : StringDesc()

    companion object {
        /**
         * Create a StringDesc from a raw string
         */
        fun raw(value: String): StringDesc = Raw(value)

        /**
         * Create a StringDesc from a string resource
         */
        fun resource(resource: StringResource): StringDesc = Resource(resource)

        /**
         * Create a StringDesc from a string resource with arguments
         */
        fun resource(resource: StringResource, vararg args: Any): StringDesc =
            ResourceFormatted(resource, args.toList())

        /**
         * Create a StringDesc for plural resources
         */
        fun plural(resource: StringResource, count: Int, vararg args: Any): StringDesc =
            Plural(resource, count, args.toList())
    }
}

/**
 * Resolve StringDesc to actual string in Compose context
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun StringDesc.resolve(): String {
    return when (this) {
        is StringDesc.Raw -> value
        is StringDesc.Resource -> stringResource(resource)
        is StringDesc.ResourceFormatted -> stringResource(resource, *args.toTypedArray())
        is StringDesc.Plural -> {
            // For now, treat as regular resource with args
            // TODO: Implement proper plural support when available in Compose Multiplatform
            stringResource(resource, *args.toTypedArray())
        }
    }
}

/**
 * Extension function to resolve StringDesc in Compose context
 */
@Composable
fun String(desc: StringDesc): String = desc.resolve()