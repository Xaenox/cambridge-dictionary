//
//  MutableValue.swift
//  iosApp
//
//  Created by Andrey on 12/02/2024.
//  Copyright © 2024 orgName. All rights reserved.
//

import shared

func mutableValue<T: AnyObject>(_ initialValue: T) -> MutableValue<T> {
    return MutableValueBuilderKt.MutableValue(initialValue: initialValue) as! MutableValue<T>
}
