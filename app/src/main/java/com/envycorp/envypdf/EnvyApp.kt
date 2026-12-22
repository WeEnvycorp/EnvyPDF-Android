package com.envycorp.envypdf

import android.app.Application

/**
 * EnvyPDF application entry point.
 *
 * Kept intentionally small: all state lives in our own Config / stores and
 * nothing from the old shared library needs initialising.
 */
class EnvyApp : Application()
