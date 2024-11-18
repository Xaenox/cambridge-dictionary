package root

data class BottomBarElement(
    val name: String,
    val openScreen: () -> Unit,
    val isSelected: Boolean,
)