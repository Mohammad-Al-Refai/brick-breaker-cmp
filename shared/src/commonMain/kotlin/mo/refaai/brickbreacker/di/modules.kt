package mo.refaai.brickbreacker.di

import mo.refaai.brickbreacker.game.GameViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

var commonModules: Module = module {
    viewModelOf(::GameViewModel)
}


fun initKoin() {
    startKoin {
        modules(commonModules)
    }
}