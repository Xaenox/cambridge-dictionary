//import SwiftUI
//import shared
//
//struct SearchView: View {
//    
//    let searchComponent: SearchComponent
//    
//    @StateValue
//    var state: SearchComponentState
//    let cancelAction: () -> Void
//    let clickOnTag: (Tag) -> Void
//    @State private var isEditing = false
//    @FocusState private var isFocused: Bool
//
//    init(
//        searchComponent: SearchComponent,
//        cancelAction: @escaping () -> Void = {},
//        clickOnTag: @escaping (Tag) -> Void = { _ in }
//    ) {
//        self.searchComponent = searchComponent
//        _state = StateValue(searchComponent.state)
//        self.cancelAction = cancelAction
//        self.clickOnTag = clickOnTag
//    }
//
//    var body: some View {
//        let searchBinding = Binding(
//            get: { state.searchQuery },
//            set: { searchComponent.onSearchQueryChanged(query: $0) }
//        )
//
//        VStack {
//            HStack {
//                TextField("Search", text: searchBinding)
//                    .padding(7)
//                    .padding(.horizontal, 25)
//                    .background(Color(.systemGray6))
//                    .cornerRadius(10)
//                    .focused($isFocused)
//                    .overlay(
//                        HStack {
//                            Image(systemName: "magnifyingglass")
//                                .foregroundColor(Color.accentSecondary)
//                                .frame(minWidth: 0, maxWidth: .infinity, alignment: .leading)
//                                .padding(.leading, 8)
//                            
//                            Button(action: {
//                                searchComponent.onSearchQueryChanged(query: "")
//                            }) {
//                                Image(systemName: "multiply.circle.fill")
//                                    .foregroundColor(Color.accentSecondary)
//                                    .padding(.trailing, 8)
//                            }.opacity(isEditing ? 1 : 0)
//                        }
//                    )
//                    .onTapGesture {
//                        withAnimation {
//                            isEditing = true
//                        }
//                    }
//                
//                if isEditing {
//                    Button(action: {
//                        withAnimation {
//                            isEditing = false
//                            searchComponent.onSearchQueryChanged(query: "")
//                            cancelAction()
//                        }
//                        
//                        // Dismiss the keyboard
//                        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
//                    }) {
//                        Text("Cancel")
//                    }
//                    .padding(.trailing, 10)
//                    .transition(.move(edge: .trailing))
//                    .foregroundColor(Color.accentSecondary)
//                    .animation(.default)
//                }
//            }
//        }
//        .onAppear {
//            isFocused = true
//        }
//        .onDisappear {
//            searchComponent.onSearchQueryChanged(query: "")
//        }
//    }
//}
