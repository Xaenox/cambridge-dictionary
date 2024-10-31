package root

data class BottomSheetElement(
    val name: String,
    val openScreen: () -> Unit,
    val isSelected: Boolean,
)