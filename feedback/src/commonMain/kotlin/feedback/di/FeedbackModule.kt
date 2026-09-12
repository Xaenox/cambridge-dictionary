package feedback.di

import feedback.data.EmailFeedbackConfig
import feedback.data.EmailFeedbackRepository
import feedback.data.EmailSender
import feedback.domain.FeedbackRepository
import feedback.domain.SendFeedbackUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

val feedbackModule = module {
    includes(platformModule)
    single { EmailFeedbackConfig() }
    single<FeedbackRepository> { EmailFeedbackRepository(get(), get()) }
    single { SendFeedbackUseCase(get(), get(), get()) }
}

expect val platformModule: Module
