package com.example.di.services

import com.example.di.models.User

// メール送信のインターフェース
trait EmailService {
  def sendWelcomeEmail(user: User): Boolean
  def sendNotification(user: User, message: String): Boolean
}

// 実際のメール送信実装
class SmtpEmailService extends EmailService {
  override def sendWelcomeEmail(user: User): Boolean = {
    println(s"[EMAIL] Sending welcome email to ${user.email}")
    // 実際の実装では SMTP サーバーに接続
    true
  }

  override def sendNotification(user: User, message: String): Boolean = {
    println(s"[EMAIL] Sending notification to ${user.email}: $message")
    // 実際の実装では SMTP サーバーに接続
    true
  }
}

// コンソール出力実装（開発用）
class ConsoleEmailService extends EmailService {
  override def sendWelcomeEmail(user: User): Boolean = {
    println(s"[CONSOLE EMAIL] Welcome ${user.name}! Email would be sent to ${user.email}")
    true
  }

  override def sendNotification(user: User, message: String): Boolean = {
    println(s"[CONSOLE EMAIL] Notification for ${user.name}: $message")
    true
  }
}

// モック実装（テスト用）
class MockEmailService extends EmailService {
  var sentEmails: List[(User, String)] = List.empty

  override def sendWelcomeEmail(user: User): Boolean = {
    sentEmails = sentEmails :+ (user, "Welcome")
    println(s"[MOCK EMAIL] Welcome email logged for ${user.email}")
    true
  }

  override def sendNotification(user: User, message: String): Boolean = {
    sentEmails = sentEmails :+ (user, message)
    println(s"[MOCK EMAIL] Notification logged for ${user.email}: $message")
    true
  }
}
