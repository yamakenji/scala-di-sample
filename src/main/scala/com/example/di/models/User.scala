package com.example.di.models

case class User(
  id: Long,
  name: String,
  email: String
)

case class CreateUserRequest(
  name: String,
  email: String
)
