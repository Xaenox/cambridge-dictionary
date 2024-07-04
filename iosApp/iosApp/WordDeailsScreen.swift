//
//  WordDeailsScreen.swift
//  Dictionary iOS
//
//  Created by Алиса Долматова on 23.06.2024.
//

import SwiftUI
import Flow


struct WordDetails:View{
    var partOfSpeech:String = "noun"
    var transcription :String = "/juːˈfɔː.ri.ə/"
    var description :String = "a feeling of great happiness, confidence, or well-being"
    var useOfWords: [String] = ["I was in a state of euphoria when I heard the news.", "There was an air of euphoria as people celebrated their victory."]
    var relatedWords: [String] = ["joy","elation", "exhilaration", "euphoria", "happiness" ]
    var title: String = "euphoria"
    var body: some View {
        VStack(alignment: .leading, spacing: 0){
            Button(action: {
                print("назад")
            }) {
                Image("navigationImage")
                    .resizable()
                    .frame(width: 24, height: 24)
                    .font(.largeTitle)
                    .foregroundColor(.black)
                    .padding(.leading, 16)
            }
            Search()
            HStack(spacing: 0){
                TitleView(titleText: title)
                Button(action: {
                    print("AAAAAAA")
                }) {
                    Image("soundImage")
                        .resizable()
                        .frame(width: 28, height: 28)
                }
                .padding(.all, 16)
            }
            VStack (alignment: .leading, spacing: 0) {
                Text(partOfSpeech)
                    .font(.system(size: 14))
                    .foregroundColor(.gray)
                    .padding(.leading, 16)
                    .padding(.bottom, 12)

                Text(transcription)
                    .font(.system(size: 14))
                    .foregroundColor(.gray)
                    .padding(.leading, 16)
                    .padding(.bottom, 12)

                Text(description)
                    .font(.system(size: 16))
                    .padding(.leading, 16)
            }
            .padding(.trailing, 16)
            Spacer().frame(height: 16)

            VStack(){
                TitleView(titleText:"Examples of \(title)") //TO DO: слово эйфория должно заменять на слово
                ForEach(useOfWords, id: \.self) { element in
                    useOfWordsText(text: element)
                }
                .padding(.top, 12)
            }
            .padding(.bottom, 16)
            Spacer()

            TitleView(titleText:"Related Words")
            Spacer()
                .frame(height: 30)
            VStack(alignment: .leading, spacing: 0){
                HFlow {
                    ForEach(relatedWords, id: \.self) { element in
                        relatedButton(textButton: element)
                    }
                }
                Spacer()
            }

            VStack(alignment:.center ) {
                Button(action: {
                    print("Add to favorites")
                }) {
                    Text("Add to favorites")
                        .frame(maxWidth: .infinity)
                        .padding(9)
                        .foregroundColor(.black)
                        .font(.system(size: 14))
                        .background(Color(hex: "#F0F2F5"))
                        .cornerRadius(8)

                }
                .padding(.horizontal)
            }
        }
        Spacer()
    }

}

struct Search: View {
    @State private var searchWord: String = ""
    var body: some View {
        HStack(alignment: .top){
            TextField("Look up a word", text: $searchWord)
                .padding(10)
                .background(Color(.systemGray6))
                .cornerRadius(8)
                .padding(.trailing, 16)
                .padding(.leading, 16)
        }
        .padding(.top, 25)
        Spacer()
            .frame(height: 20)
    }
}


struct TitleView: View {
    var titleText:String
    var body: some View {
        Text(titleText)
            .font(.system(size: 20))
            .padding(.leading, 16)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}



struct useOfWordsText: View {
    var text: String
    var body: some View {
        Text(text)
            .font(.system(size: 16))
            .padding(.bottom, 2)
    }
}

struct relatedButton : View {
    var textButton: String
    var body: some View {
        Button(action: {
            print("Related Words")
        }) {
            Text(textButton)
                .padding(9)
                .foregroundColor(.black)
                .font(.custom("Newsreader-Regular.ttf", size: 14))
                .background(Color(hex: "#F0F2F5"))
                .cornerRadius(8)
        }
        .fixedSize(horizontal: true, vertical: false)
        .padding(.leading, 12)
    }
}


#Preview {
    WordDetails()
}

