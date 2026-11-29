package com.deerlu.app.data.api

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
