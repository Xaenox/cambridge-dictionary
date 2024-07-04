//
//  ContentView.swift
//  Dictionary iOS
//
//  Created by Алиса Долматова on 18.06.2024.
//

import SwiftUI

struct MainScreen: View {

    @State private var searchWord: String = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 0){
            HStack(alignment: .top, spacing: 0) {
                Text("Cambridge Dictionary")
                    .padding(.leading, 16)
                Spacer()
                Image(systemName: "chevron.down")
                    .font(.largeTitle)
                    .foregroundColor(.black)
                    .padding(.trailing, 16)

            }
            .padding(.top, 25)
            Spacer()
                .frame(height: 20)
            HStack{
                TextField("Look up a word", text: $searchWord)
                    .padding(10)
                    .background(Color(.systemGray6))
                    .cornerRadius(8)
                    .padding(.trailing, 16)
                    .padding(.leading, 16)
            }
            Spacer()
                .frame(height: 20)
            HStack(alignment: .top, spacing: 0) {
                Text("Word of the Day")
                    .font(.headline)
            }
            .padding(.leading, 16)
            Spacer()
                .frame(height: 5)

            HStack(alignment: .top) {
                Image("flabbergastImage")
                    .resizable()
                    .frame(width: 50, height: 50)
                    .cornerRadius(8)
                VStack(alignment: .leading) {
                    Text("flabbergast")
                        .padding(.bottom, 2)
                    Text("to surprise someone so much that they do not know what to say or do")
                        .foregroundColor(.gray)
                        .padding(.bottom, 2)
                    Text("verb")
                        .foregroundColor(.gray)
                }
                .padding(.leading, 8)
                
            }
            .padding()
            Spacer()
                .frame(height: 20)

          HStack(alignment: .top){
              VStack(alignment: .leading){
                    Text("Recent Searches")
                      .font(.headline)
                      .padding(.bottom, 16)
                    Text("oblivion")
                      .padding(.bottom, 16)
                    Text("zeitgeist")
                      .padding(.bottom, 16)
                    Text("vapid")
                }
              .padding(.leading, 16)
            }
            Spacer()
        }
    }
}

#Preview {
    MainScreen()
}
