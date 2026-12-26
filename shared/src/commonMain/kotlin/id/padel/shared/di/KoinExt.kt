package id.padel.shared.di

import org.koin.core.Koin
import org.koin.mp.KoinPlatform

/** Akses Koin global lintas platform (Koin 4.x) dari UI. */
fun appKoin(): Koin = KoinPlatform.getKoin()

inline fun <reified T : Any> appGet(): T = appKoin().get()
