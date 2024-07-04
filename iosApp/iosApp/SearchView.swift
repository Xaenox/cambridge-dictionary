//
//  SearchView.swift
//  Dictionary iOS
//
//  Created by Алиса Долматова on 19.06.2024.
//

import SwiftUI
import Flow

struct WordInfo: Hashable {
    let wordText:String
    let descriptionText:String
    let sound:String
}

struct SearchView: View {
    @State private var searchWord: String = ""
    private var valuesButtons: [String] = ["All", "Nouns", "Adjectives", "Verbs"]
    private var words: [WordInfo] = [WordInfo(wordText: "be", descriptionText: "to exist in a state of being", sound: "AAAAAA"),WordInfo(wordText: "be", descriptionText: "to exist in a state of being", sound: "AAAAAA")]

    var body: some View {
        VStack(alignment: .leading, spacing: 0){
            // можно вынести в отдельную структуру и код будет более читаемый
            HStack(alignment: .top){
                TextField("Look up a word", text: $searchWord)
                    .padding(10)
                    .background(Color(.systemGray6))
                    .cornerRadius(8)
                    .padding(.trailing, 16)
                    .padding(.leading, 16)
            }
            .padding(.top, 25)
            // конец
            Spacer()
                .frame(height: 20)

            // можно вынести в отдельную структуру и код будет более читаемый
            HStack(alignment: .top, spacing: 0){
                Spacer().frame(width: 4)
                ForEach(valuesButtons, id: \.self) { element in
                    ChipButton(buttonText: element)
                }
                Spacer().frame(width: 16)
            }
            //конец

            VStack(alignment: .leading, spacing: 0) {
                ForEach(words, id: \.self) { element in
                    // можно вынести в отдельную структуру и код будет более читаемый
                    HStack(alignment: .center, spacing: 0){
                        VStack (alignment: .leading, spacing: 0) {
                            SearchingResult(wordText: element.wordText,
                                            descriptionText: element.descriptionText,
                                            sound: element.sound)
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                        Button(action: {
                            print("AAAAAAA")
                        }) {
                            Image("soundImage")
                                .resizable()
                                .frame(width: 28, height: 28)
                        }
                        .padding(.all, 16)
                        Spacer()
                    }
                    .padding(.top, 16)
                }
                Spacer()
            }
            .padding(.leading, 16)
        }
    }

    struct ChipButton: View {
        var buttonText: String

        var body: some View {
            Button(action: {
                print(buttonText)
            }) {
                Text(buttonText)
                    .background(.clear)
                    .foregroundColor(.black)
                    .font(.system(size: 14))
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
            }
            .background(RoundedRectangle(cornerRadius: 8).stroke(Color.gray, lineWidth: 1))
            .fixedSize(horizontal: true, vertical: false)
            .padding(.leading, 12)
        }
    }

    struct SearchingResult: View {
        var wordText: String
        var descriptionText: String
        var sound: String
        var body: some View {
            Text(wordText)
                .font(.system(size: 16))
                .padding(.bottom, 5)
            Text(descriptionText)
                .font(.system(size: 16))
                .foregroundColor(.gray)
        }
    }
}

#Preview {
    SearchView()
}
