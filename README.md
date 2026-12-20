# Shopkeeper

**Run your online store from your phone** — sales, orders and stock, live. An open-source Android app
built on [Tablestone](https://tablestone.fluxionlabs.org), the platform for hosting, serverless functions
and MySQL, and its [Android library](https://tablestone.fluxionlabs.org/libraries/).

Shopkeeper works with any store made from Tablestone's
[Online store template](https://tablestone.fluxionlabs.org/templates/#store).

| | |
|---|---|
| **Sales** | Revenue, orders to pack, a 14-day sales chart, best sellers and low-stock alerts |
| **Orders** | Filter by status; open an order and mark it paid, shipped or cancelled |
| **Products** | Change stock with a tap, take products off sale, edit prices and descriptions |

Download the latest APK from [Releases](../../releases) or from
[tablestone.fluxionlabs.org/apps/shopkeeper](https://tablestone.fluxionlabs.org/apps/shopkeeper/).

## How it uses Tablestone

Everything goes through the `com.tablestone.Tablestone` class from `tablestone.aar` — see
[`Shop.kt`](app/src/main/java/space/tablestone/shopkeeper/Shop.kt):

```kotlin
val ts = Tablestone("https://tablestone.fluxionlabs.org/api", File(filesDir, "creds.json").path)
ts.loginApiKey("ts_…")                                   // an API key from your dashboard

// the dashboard: one query() call, four SQL statements against the store's MySQL database
ts.query("you_12345678_shop", "SELECT COUNT(*) AS orders, SUM(total_cents) AS revenue FROM orders; …")

// orders and products: the store's own serverless functions, called directly on its site
ts.invoke("shop-orders", "PATCH", """{"id": 7, "status": "shipped"}""",
          """{"Content-Type": "application/json", "X-Admin-Password": "…"}""")
```

## Using it

1. Create a space on [Tablestone](https://tablestone.fluxionlabs.org), make a database called `shop`,
   and deploy the Online store template (its README has the store's admin password).
2. Dashboard → **API keys** → create a key.
3. Open Shopkeeper and enter the key and the store's admin password.

## Building

Requirements: JDK 17, the Android SDK (compileSdk 35), Gradle 8.11+.

```sh
sh scripts/fetch-library.sh      # downloads tablestone.aar into app/libs/
gradle assembleDebug             # -> app/build/outputs/apk/debug/app-debug.apk
```

Kotlin, Jetpack Compose and Material 3; min Android 8.0 (API 26).
`app/src/androidTest/…/TourTest.kt` is an instrumented walk-through you can run against your own store:
`-e apiKey ts_… -e adminPassword …`.

## License

MIT — see [LICENSE](LICENSE).
