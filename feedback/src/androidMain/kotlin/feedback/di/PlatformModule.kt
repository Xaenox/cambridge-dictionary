package feedback.di

import feedback.data.EmailSender
import feedback.data.PlatformEmailSender
import org.koin.dsl.module

actual val platformModule = module {
    single<EmailSender> { PlatformEmailSender(get()) }
}