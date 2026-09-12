package feedback.data

interface EmailSender {
    fun sendEmail(toEmail: String, subject: String, body: String)
}

expect class PlatformEmailSender : EmailSender {
    override fun sendEmail(toEmail: String, subject: String, body: String)
}
