package com.envycorp.envypdf.extensions

import android.content.Context
import com.envycorp.envypdf.helpers.Config

val Context.config: Config get() = Config.newInstance(applicationContext)
