package com.diandian.bookkeeping.core.network.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiKeyInterceptor

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ServerConfigInterceptor
